package com.anti.fraud.modules.classroom.mapper;

import com.anti.fraud.modules.classroom.entity.WrongQuestion;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 错题本Mapper
 */
@Mapper
public interface WrongQuestionMapper extends BaseMapper<WrongQuestion> {

    /**
     * 查询用户的错题列表
     */
    @Select("SELECT * FROM wrong_question WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<WrongQuestion> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询用户未掌握的错题
     */
    @Select("SELECT * FROM wrong_question WHERE user_id = #{userId} AND mastered = FALSE ORDER BY create_time DESC")
    List<WrongQuestion> selectNotMastered(@Param("userId") Long userId);

    /**
     * 增加复习次数
     */
    @Update("UPDATE wrong_question SET review_count = review_count + 1, last_review_time = NOW() WHERE id = #{id}")
    int incrementReviewCount(@Param("id") Long id);

    /**
     * 标记为已掌握
     */
    @Update("UPDATE wrong_question SET mastered = TRUE WHERE id = #{id}")
    int markMastered(@Param("id") Long id);

    /**
     * 统计用户错题数量
     */
    @Select("SELECT COUNT(*) FROM wrong_question WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    /**
     * 统计用户未掌握错题数量
     */
    @Select("SELECT COUNT(*) FROM wrong_question WHERE user_id = #{userId} AND mastered = FALSE")
    int countNotMastered(@Param("userId") Long userId);
}
