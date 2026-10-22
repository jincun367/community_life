package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.test1.common.Result;
import org.test.test1.entity.Anime;

import java.util.List;
import java.util.ArrayList;


@CrossOrigin(origins = "*")
@Tag(name = "导航栏模块", description = "导航栏相关接口")
@RestController
@RequestMapping("/anime")
public class AnimeController {

    @GetMapping("/list")
    @Operation(summary = "获取导航栏列表", description = "返回预定义的导航栏数据")
    public Result<List<Anime>> list() {
        List<Anime> list = new ArrayList<>();
        list.add(new Anime(1, "主页", "/"));
        list.add(new Anime(2, "交易市场", "/market"));
        list.add(new Anime(3, "正义法庭", "/court"));
        list.add(new Anime(4, "社交圈", "/social"));
        list.add(new Anime(5, "加入我们", "/join"));
        return Result.ok(list);
    }
}
