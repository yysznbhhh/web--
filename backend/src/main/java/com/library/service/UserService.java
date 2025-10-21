package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.dto.PageResponse;
import com.library.dto.UserResponse;
import com.library.entity.Borrowing;
import com.library.entity.User;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BorrowingMapper;
import com.library.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * 用户服务
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BorrowingMapper borrowingMapper;

    /**
     * 获取当前用户信息
     */
    public UserResponse getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户不存在");
        }
        return UserResponse.fromUser(user);
    }

    /**
     * 查询所有用户（管理员）
     */
    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Page<User> pageRequest = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_at");

        IPage<User> result = userMapper.selectPage(pageRequest, queryWrapper);

        var userResponses = result.getRecords().stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());

        return new PageResponse<>(
                userResponses,
                result.getTotal(),
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getPages()
        );
    }

    /**
     * 启用/禁用用户账户（管理员）
     */
    @Transactional
    public UserResponse toggleUserStatus(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户不存在");
        }

        user.setEnabled(!user.getEnabled());
        userMapper.updateById(user);

        return UserResponse.fromUser(user);
    }

    /**
     * 查询指定用户的借阅记录（管理员）
     */
    public PageResponse<Borrowing> getUserBorrowings(Long userId, int page, int size) {
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户不存在");
        }

        Page<Borrowing> pageRequest = new Page<>(page, size);
        QueryWrapper<Borrowing> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");

        IPage<Borrowing> result = borrowingMapper.selectPage(pageRequest, queryWrapper);

        return new PageResponse<>(
                result.getRecords(),
                result.getTotal(),
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getPages()
        );
    }
}
