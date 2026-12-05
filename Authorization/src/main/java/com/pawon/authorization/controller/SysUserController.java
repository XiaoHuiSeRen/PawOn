package com.pawon.authorization.controller;


import com.pawon.authorization.domain.SysUser;
import com.pawon.authorization.domain.dto.LoginOrRegisterDto;
import com.pawon.authorization.domain.dto.ModifyPasswordDto;
import com.pawon.authorization.domain.dto.UpdateUserDto;
import com.pawon.authorization.domain.dto.UserListQueryDto;
import com.pawon.authorization.domain.vo.CodeVo;
import com.pawon.authorization.domain.vo.UserInfoVo;
import com.pawon.authorization.domain.vo.UserInfoVoForCards;
import com.pawon.authorization.service.ISysUserService;
import com.pawon.common.Exception.AuthorizationException;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.Exception.UpdateOperationException;
import com.pawon.common.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户认证控制器
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-18
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "账户相关操作")
public class SysUserController {

    @Autowired
    private ISysUserService sysUserService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<String> loginOrRegister(
            @Parameter(description = "认证参数")
            @RequestBody LoginOrRegisterDto dto
    ) throws AuthorizationException {
        return Result.success("登录成功", sysUserService.loginOrRegister(dto));
    }

    @Operation(summary = "获取验证码")
    @GetMapping("/getCode")
    public Result<CodeVo> getCode() {
        return Result.success("验证码获取成功", sysUserService.getCode());
    }

    @Operation(summary = "获取账户信息")
    @GetMapping("/getUserInfo")
    public Result<UserInfoVo> getUserInfo() throws QueryOperationException {
        return Result.success("账户信息获取成功", sysUserService.getUserInfo());
    }

    @Operation(summary = "修改账户信息")
    @PostMapping("/update")
    public Result<String> update(
            @Parameter(description = "修改数据")
            @RequestBody UpdateUserDto dto
    ) {
        sysUserService.updateUser(dto);
        return Result.success("账户信息修改成功");
    }

    @Operation(summary = "修改密码")
    @PostMapping("/modifyPassword")
    public Result<String> modifyPassword(
            @Parameter(description = "手机号")
            @RequestBody ModifyPasswordDto dto
            ) throws AuthorizationException {
        sysUserService.modifyPassword(dto);
        return Result.success("密码修改成功");
    }

    @Operation(summary = "获取所有用户数")
    @GetMapping("/getAllUserCount")
    public Result<Long> getAllUserCount() {
        return Result.success("用户数获取成功", sysUserService.count());
    }

    @Operation(summary = "获取所有用户信息")
    @GetMapping("/getAllUsers")
    public Result<List<UserInfoVo.SimplifyUserInfoVo>> getAllUsers() {
        return Result.success("用户信息获取成功", sysUserService.getAllUserInfo());
    }

    @Operation(summary = "用户管理数据卡片")
    @GetMapping("/getUserCardsData")
    public Result<UserInfoVoForCards> getUserCardsData() {
        return Result.success("用户信息获取成功", sysUserService.getUserCardsData());
    }

    @Operation(summary = "获取用户列表")
    @GetMapping("/getUserList")
    public Result<List<UserInfoVo>> getUserList(
            @Parameter(description = "查询参数") UserListQueryDto dto
            ) {
        return Result.success("用户列表获取成功", sysUserService.getUserList(dto));
    }

    @Operation(summary = "获取用户详细信息")
    @GetMapping("/getUserDetail/{id}")
    public Result<UserInfoVo> getUserDetail(
            @Parameter(description = "用户ID")
            @PathVariable Long id
    ) {
        return Result.success("用户详细信息获取成功", sysUserService.getUserDetail(id));
    }

    @Operation(summary = "更改账户状态")
    @PostMapping("/changeStatus/{id}")
    public Result<String> changeStatus(
            @Parameter(description = "用户ID")
            @PathVariable Long id
    ) throws UpdateOperationException {
        sysUserService.changeStatus(id);
        return Result.success("账户状态更改成功");
    }

    @Operation(summary = "删除用户")
    @PostMapping("/deleteUser/{id}")
    public Result<String> deleteUser(
            @Parameter(description = "用户ID")
            @PathVariable Long id
    ) {
        sysUserService.deleteUser(id);
        return Result.success("用户删除成功");
    }



}
