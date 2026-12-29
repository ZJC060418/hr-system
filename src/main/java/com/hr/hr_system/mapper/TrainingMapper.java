package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Training;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TrainingMapper {
    List<Training> findAll();
    Training findById(Long id);
    void insert(Training training);
    void update(Training training);
    void delete(Long id);
}
