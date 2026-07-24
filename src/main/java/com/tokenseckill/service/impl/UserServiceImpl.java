package com.tokenseckill.service.impl;

 import cn.hutool.core.bean.BeanUtil;
 import cn.hutool.core.bean.copier.CopyOptions;
 import cn.hutool.core.lang.UUID;
 import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.dto.LoginFormDTO;
import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.UserDTO;
import com.tokenseckill.mapper.UserMapper;
import com.tokenseckill.service.IUserService;
import com.tokenseckill.utils.RegexUtils;
import com.tokenseckill.utils.SystemConstants;
 import com.tokenseckill.utils.UserHolder;
 import lombok.extern.slf4j.Slf4j;

 import org.springframework.data.redis.connection.BitFieldSubCommands;
 import org.springframework.data.redis.core.StringRedisTemplate;
 import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;


 import java.time.LocalDateTime;
 import java.time.format.DateTimeFormatter;
 import java.util.HashMap;
 import java.util.List;
 import java.util.Map;
 import java.util.concurrent.TimeUnit;

 import static com.tokenseckill.utils.RedisConstants.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDTO> implements IUserService {

    private final StringRedisTemplate stringRedisTemplate;

    public UserServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public Result sendCode(String phone, HttpSession session) {
        // 1、判断手机号是否合法
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号格式不正确");
        }
        // 2、手机号合法，生成验证码，并保存到Redis中
        String code = RandomUtil.randomNumbers(6);
        stringRedisTemplate.opsForValue().set(LOGIN_CODE_KEY + phone, code, LOGIN_CODE_TTL, TimeUnit.MINUTES);
        // 3、发送验证码
        log.debug("发送短信验证码成功，验证码:{}", code);
        return Result.ok();
    }

    @Override
    public Result login(LoginFormDTO loginForm, HttpSession session) {
        String phone = loginForm.getPhone();
        String code = loginForm.getCode();
        // 1、判断手机号是否合法
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号格式不正确");
        }
        // 2、从redis获取并判断验证码是否正确
        String cacheCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + phone);
        if (code == null || !code.equals(cacheCode)) {
            return Result.fail("验证码不正确");
        }
        // 3、判断手机号是否是已存在的用户
        UserDTO user = query().eq("phone", phone).one();
        if (user == null) {
            // 用户不存在，需要注册
            user = createUserWithPhone(phone);
        }
        // 4、保存用户信息到Redis中，便于后面逻辑的判断（比如登录判断、随时取用户信息，减少对数据库的查询）
        // 4.1 创建一个随机的token，作为登录令牌
        String token = UUID.randomUUID().toString(true);
        // 4.2 将User对象转为Hash存储
        com.tokenseckill.dto.UserDTO userDTO = BeanUtil.copyProperties(user, com.tokenseckill.dto.UserDTO.class);
        Map<String, Object> userMap = BeanUtil.beanToMap(userDTO,new HashMap<>(),
                CopyOptions.create()
                        .setIgnoreNullValue(true)
                        .setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()));
        // 4.3 存储
        String tokenKey = LOGIN_USER_KEY + token;
        stringRedisTemplate.opsForHash().putAll(tokenKey, userMap);
        // 4.4 设置token有效期
        stringRedisTemplate.expire(tokenKey, LOGIN_USER_TTL, TimeUnit.MINUTES);
        // 5、返回token给前端
        return Result.ok(token);
    }

    @Override
    public Result sign() {
        // 1、获取当前登录用户
        Long userId = UserHolder.getUser().getId();
        // 2、获取日期
        LocalDateTime now = LocalDateTime.now();
        // 3、key：sign:用户ID:年:月
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyy:MM"));
        String key = USER_SIGN_KEY + userId + keySuffix;
        // 4、获取offset  今天是本月的第几天   offset是从0开始的   而DayofMonth是从1开始的
        int dayOfMonth = now.getDayOfMonth() - 1;
        // 5、写入Redis存储bitMap   setbit key offset 1/0
        stringRedisTemplate.opsForValue().setBit(key, dayOfMonth, true);
        return Result.ok();
    }

    @Override
    public Result signCount() {
        // 1、本月截止今天为止的所有的签到记录
        // 1.1获取key sign:用户id:yyyy:MM
        Long userId = UserHolder.getUser().getId();
        String nowMonth = LocalDateTime.now().format(DateTimeFormatter.ofPattern(":yyyy:MM"));
        String key = USER_SIGN_KEY + userId + nowMonth;

        // 1.2获取今天是第几天   今天第几天就应该获取几个数字
        int dayOfMonth = LocalDateTime.now().getDayOfMonth();

        // 1.3 从Redis获取数据得到十进制数字     bifField  key  get  u count offset
        List<Long> result = stringRedisTemplate.opsForValue().bitField(
                key, BitFieldSubCommands.create()
                        .get(BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth))
                        .valueAt(0));
        if (result == null || result.isEmpty()) {
            //没有签到结果
            return Result.ok(0);
        }
        Long number = result.get(0);
        if (number == null || number == 0) {
            return Result.ok(0);
        }

        // 2、解析数字(循环遍历)
        int count = 0;
        while (true) {
            // 2.1 让number和1作与运算，得到最后一个位的值
            if ((number & 1) == 0) {
                // 2.2 如果为0 则未签到
                break;
            } else {
                // 2.3 如果为1 则已签到
                count++;

            }
            // 2.4 把数字右移一位
            number >>>= 1;
        }
        return Result.ok(count);
    }

    private UserDTO createUserWithPhone(String phone) {
        // 1.创建用户
        UserDTO user = new UserDTO();
        user.setPhone(phone);
        user.setNickName(SystemConstants.USER_NICK_NAME_PREFIX + RandomUtil.randomString(10));
        // 2.保存用户
        save(user);
        return user;
    }
}

