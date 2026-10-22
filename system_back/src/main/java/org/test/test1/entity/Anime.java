package org.test.test1.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(description = "导航栏项实体")
public class Anime {
    @Schema(description = "导航项编号", example = "1")
    private Integer id;

    @Schema(description = "导航项名称", example = "主页")
    private String name;

    @Schema(description = "路由路径", example = "/")
    private String path;

    public Anime(Integer id, String name, String path) {
        this.id = id;
        this.name = name;
        this.path = path;
    }

}