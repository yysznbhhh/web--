package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.Borrowing;
import org.apache.ibatis.annotations.Mapper;

/**
 * 借阅记录Mapper接口
 */
@Mapper
public interface BorrowingMapper extends BaseMapper<Borrowing> {
}
