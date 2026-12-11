package com.example.resourcemanagement.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(Long id) {
        super("未找到 ID 为 " + id + " 的资源");
    }
}
