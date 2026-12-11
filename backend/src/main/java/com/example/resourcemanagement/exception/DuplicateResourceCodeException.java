package com.example.resourcemanagement.exception;

public class DuplicateResourceCodeException extends RuntimeException {

    public DuplicateResourceCodeException(String code) {
        super("资源编号 " + code + " 已存在");
    }
}
