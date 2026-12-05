package com.pawon.authorization.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pawon.authorization.domain.SysUser;
import com.pawon.authorization.domain.dto.LoginOrRegisterDto;
import com.pawon.authorization.domain.dto.ModifyPasswordDto;
import com.pawon.authorization.domain.dto.UpdateUserDto;
import com.pawon.authorization.domain.dto.UserListQueryDto;
import com.pawon.authorization.domain.vo.CodeVo;
import com.pawon.authorization.domain.vo.UserInfoVo;
import com.pawon.authorization.domain.vo.UserInfoVoForCards;
import com.pawon.common.Exception.AuthorizationException;
import com.pawon.common.Exception.QueryOperationException;
import com.pawon.common.Exception.UpdateOperationException;

import java.util.List;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author XiaoHuiSeRen
 * @since 2026-09-18
 */
public interface ISysUserService extends IService<SysUser> {

    String loginOrRegister(LoginOrRegisterDto dto) throws AuthorizationException;

    CodeVo getCode();

    void updateUser(UpdateUserDto dto);

    UserInfoVo getUserInfo() throws QueryOperationException;

    void modifyPassword(ModifyPasswordDto dto) throws AuthorizationException;

    List<UserInfoVo.SimplifyUserInfoVo> getAllUserInfo();

    UserInfoVoForCards getUserCardsData();

    List<UserInfoVo> getUserList(UserListQueryDto dto);

    UserInfoVo getUserDetail(Long id);

    void changeStatus(Long id) throws UpdateOperationException;

    void deleteUser(Long id);
}
