package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Group;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GroupMapper {
    List<Group> findAll();
    List<Group> findByDepartmentId(Long departmentId);
    void insert(Group group);
}
