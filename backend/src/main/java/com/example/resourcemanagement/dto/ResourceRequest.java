package com.example.resourcemanagement.dto;

import com.example.resourcemanagement.model.ResourceStatus;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ResourceRequest {

    @NotBlank(message = "资源编号不能为空")
    @Size(max = 32, message = "资源编号不能超过 32 个字符")
    private String code;

    @NotBlank(message = "资源名称不能为空")
    @Size(max = 80, message = "资源名称不能超过 80 个字符")
    private String name;

    @NotBlank(message = "资源分类不能为空")
    @Size(max = 40, message = "资源分类不能超过 40 个字符")
    private String category;

    @NotNull(message = "资源数量不能为空")
    @Min(value = 0, message = "资源数量不能小于 0")
    private Integer quantity;

    @NotNull(message = "资源状态不能为空")
    private ResourceStatus status;

    @NotBlank(message = "负责人不能为空")
    @Size(max = 40, message = "负责人不能超过 40 个字符")
    private String owner;

    @NotBlank(message = "存放位置不能为空")
    @Size(max = 100, message = "存放位置不能超过 100 个字符")
    private String location;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String description;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public ResourceStatus getStatus() {
        return status;
    }

    public void setStatus(ResourceStatus status) {
        this.status = status;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
