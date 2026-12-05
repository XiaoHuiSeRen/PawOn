package com.pawon.catanddogspecies.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CatAndDogSpeciesVo {

    private Integer id;

    private String name;

    private String englishName;

    private String type;

    private String pic;

    private String shortDesc;

    private String description;

    private String characteristics;

    private String suitableFor;

    private String size;

    private String lifespan;

    private String weight;

    private String careLevel;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // 标签名称
    private List<String> tagName;

    // 建议内容
    private List<String> tipContent;

}
