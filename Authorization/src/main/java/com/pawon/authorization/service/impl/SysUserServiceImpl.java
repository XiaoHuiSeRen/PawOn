package com.pawon.authorization.service.impl;

import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pawon.authorization.Utils.JwtUtil;
import com.pawon.authorization.domain.SysRole;
import com.pawon.authorization.domain.SysUser;
import com.pawon.authorization.domain.SysUserRole;
import com.pawon.authorization.domain.dto.LoginOrRegisterDto;
import com.pawon.authorization.domain.dto.ModifyPasswordDto;
import com.pawon.authorization.domain.dto.UpdateUserDto;
import com.pawon.authorization.domain.dto.UserListQueryDto;
import com.pawon.authorization.domain.enums.Roles;
import com.pawon.authorization.domain.vo.CodeVo;
import com.pawon.authorization.domain.vo.UserInfoVo;
import com.pawon.authorization.domain.vo.UserInfoVoForCards;
import com.pawon.authorization.mapper.SysUserMapper;
import com.pawon.authorization.service.ISysRoleService;
import com.pawon.authorization.service.ISysUserRoleService;
import com.pawon.authorization.service.ISysUserService;
import com.pawon.common.Exception.AuthorizationException;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.Exception.UpdateOperationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-18
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    @Autowired
    private JwtUtil jwt;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private ISysUserRoleService userRoleService;

    @Autowired
    private ISysRoleService roleService;

    @Override
    public String loginOrRegister(LoginOrRegisterDto dto) throws AuthorizationException {
        String password = dto.getPassword();
        String phone = dto.getPhone();
        String type = dto.getType();

        if (password == null || phone == null) {
            throw new AuthorizationException("登录凭证不能为空");
        }

        if (dto.getCode() == null) {
            throw new AuthorizationException("验证码不能为空");
        }

        if (!redis.hasKey(dto.getId())) {
            throw new AuthorizationException("验证码已过期");
        }

        // 存在性校验
        SysUser user = null;
        if (!phone.isEmpty()) {
            user = getOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getPhone, phone)
            );
        }

        if (user != null && user.getStatus() == 0) throw new AuthorizationException("账户已禁用");

        if (user == null) {
            // 来源为用户操作时 账户不存在自动注册
            if (type.equals(Roles.NORMAL_USER.getDescription())) {
                user = new SysUser();
                user.setPhone(phone);
                user.setUsername("");
                user.setPassword(encoder.encode(password));
                save(user);

                userRoleService.save(
                        new SysUserRole()
                                .setUserId(user.getId())
                                .setRoleId(3L)
                );
            }
        }

        // 获取账户对应的权限标识
        List<Long> roleIds = null;
        if (user != null) {
            roleIds = userRoleService.list(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, user.getId())
            ).stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        }

        List<String> sysRoles = roleService.list(new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
        ).stream().map(SysRole::getRoleCode).toList();

        // 判断权限标识对应角色是否与登录来源匹配 避免越权
        if (!sysRoles.contains(type)) throw new AuthorizationException("账户不存在");

        if (user != null && !encoder.matches(password, user.getPassword())) {
            throw new AuthorizationException("密码错误");
        }

        // 验证码校验
        String code = redis.opsForValue().get(dto.getId());
        if (code != null && !StrUtil.equals(dto.getCode().toUpperCase(), code.toUpperCase())) {
            throw new AuthorizationException("验证码错误");
        }

        // 删除验证码
        redis.delete(dto.getId());

        // 生成token
        String token = jwt.generateTokenWithId(user.getId().toString());
        return "Bearer " + token;
    }

    @Override
    public CodeVo getCode() {
        LineCaptcha captcha = new LineCaptcha(200, 100, 4, 20);
        String code = captcha.getCode();
        String uuid = IdUtil.simpleUUID();

        redis.opsForValue().set(uuid, code, 5, TimeUnit.MINUTES);

        return new CodeVo(uuid, "data:image/png;base64," + captcha.getImageBase64());
    }

    @Override
    public void updateUser(UpdateUserDto dto) {
        String nickName = dto.getNickname();
        String phone = dto.getPhone();
        String email = dto.getEmail();
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        update(new LambdaUpdateWrapper<SysUser>()
                .set(!nickName.isBlank(), SysUser::getNickname, nickName)
                .set(!nickName.isBlank(), SysUser::getUsername, nickName)
                .set(!phone.isBlank(), SysUser::getPhone, phone)
                .set(!email.isBlank(), SysUser::getEmail, email)
                .eq(SysUser::getId, Long.parseLong(id))
        );
    }

    @Override
    public UserInfoVo getUserInfo() throws QueryOperationException {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();

        SysUser user = getById(Long.parseLong(id));
        if (user == null) throw new QueryOperationException("用户不存在");
        return BeanUtil.copyProperties(user, UserInfoVo.class);
    }

    @Override
    public void modifyPassword(ModifyPasswordDto dto) throws AuthorizationException {
        String phone = dto.getPhone();
        String password = dto.getPassword();
        String code = dto.getCode();
        String id = dto.getId();
        String type = dto.getType();

        if (!redis.hasKey(id)) {
            throw new AuthorizationException("验证码已过期");
        }

        // 存在性校验
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone)
                .eq(SysUser::getStatus, true)
        );

        if (user == null) throw new AuthorizationException("用户不存在");

        // 获取账户对应的权限标识
        List<Long> roleIds = userRoleService.list(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, user.getId())
        ).stream().map(SysUserRole::getRoleId).collect(Collectors.toList());

        List<String> sysRoles = roleService.list(new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
        ).stream().map(SysRole::getRoleCode).toList();

        // 判断权限标识对应角色是否与登录来源匹配 避免越权
        if (!sysRoles.contains(type)) throw new AuthorizationException("账户不存在");

        if (!StrUtil.equals(code.toUpperCase(), Objects.requireNonNull(redis.opsForValue().get(id)).toUpperCase())) {
            throw new AuthorizationException("验证码错误");
        }

        update(new LambdaUpdateWrapper<SysUser>()
                .set(SysUser::getPassword, encoder.encode(password))
                .eq(SysUser::getPhone, phone)
        );
    }

    @Override
    public List<UserInfoVo.SimplifyUserInfoVo> getAllUserInfo() {
        List<SysUser> users = list(new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, true));
        return users.stream().map(user -> BeanUtil.copyProperties(user, UserInfoVo.SimplifyUserInfoVo.class)).collect(Collectors.toList());
    }

    @Override
    public UserInfoVoForCards getUserCardsData() {
        // 用户总数
        Long totalUserCount = count();

        // 激活用户数
        Long activeUserCount = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, true));

        // 禁用用户数
        Long disabledUserCount = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, false));

        return new UserInfoVoForCards(totalUserCount, activeUserCount, disabledUserCount);
    }

    @Override
    public List<UserInfoVo> getUserList(UserListQueryDto dto) {
        Page<SysUser> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<SysUser> users = list(page, new LambdaQueryWrapper<SysUser>()
                .like(StrUtil.isNotBlank(dto.getNickname()), SysUser::getNickname, dto.getNickname())
                .eq(StrUtil.isNotBlank(dto.getPhone()), SysUser::getPhone, dto.getPhone())
                .eq(dto.getStatus() != null, SysUser::getStatus, dto.getStatus())
        );
        return users.stream().map(user -> BeanUtil.copyProperties(user, UserInfoVo.class)).collect(Collectors.toList());
    }

    @Override
    public UserInfoVo getUserDetail(Long id) {
        SysUser user = getById(id);
        return BeanUtil.copyProperties(user, UserInfoVo.class);
    }

    @Override
    public void changeStatus(Long id) throws UpdateOperationException {
        // 启用/禁用账户
        SysUser sysUser = getById(id);
        boolean update = update(new LambdaUpdateWrapper<SysUser>()
                .set(SysUser::getStatus, sysUser.getStatus() == 1 ? 0 : 1)
                .eq(SysUser::getId, sysUser.getId())
        );
        if (!update) throw new UpdateOperationException("更新失败");
    }

    @Override
    public void deleteUser(Long id) {
        removeById(id);
    }
}
