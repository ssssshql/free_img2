package com.freeimg.controller;

import com.freeimg.common.Result;
import com.freeimg.entity.PromptTemplate;
import com.freeimg.mapper.PromptTemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/prompt-templates")
@RequiredArgsConstructor
public class PromptTemplateController {

    private final PromptTemplateMapper promptTemplateMapper;

    @GetMapping("/categories")
    public Result<List<String>> categories() {
        LambdaQueryWrapper<PromptTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(PromptTemplate::getCategory)
               .isNotNull(PromptTemplate::getCategory)
               .ne(PromptTemplate::getCategory, "");
        List<String> cats = promptTemplateMapper.selectList(wrapper).stream()
                .map(PromptTemplate::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        return Result.ok(cats);
    }

    @GetMapping("/{id}")
    public Result<PromptTemplate> detail(@PathVariable Long id) {
        PromptTemplate tpl = promptTemplateMapper.selectById(id);
        if (tpl == null) return Result.fail("模板不存在");
        return Result.ok(tpl);
    }

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long seed,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "18") int size) {
        LambdaQueryWrapper<PromptTemplate> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isBlank()) {
            wrapper.eq(PromptTemplate::getCategory, category);
        }
        long total = promptTemplateMapper.selectCount(wrapper);
        String orderBy = seed != null ? "ORDER BY RAND(" + seed + ")" : "ORDER BY sort_order ASC";
        wrapper.last(orderBy + " LIMIT " + size + " OFFSET " + (page - 1) * size);
        List<PromptTemplate> records = promptTemplateMapper.selectList(wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return Result.ok(data);
    }
}
