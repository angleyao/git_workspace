package com.example.resourcemanagement.config;

import com.example.resourcemanagement.model.Resource;
import com.example.resourcemanagement.model.ResourceStatus;
import com.example.resourcemanagement.repository.ResourceRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeResources(ResourceRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.saveAll(List.of(
                    resource("DEV-001", "ThinkPad X1 Carbon", "办公设备", 12,
                            ResourceStatus.AVAILABLE, "张伟", "A 座 3 层设备间", "移动办公笔记本电脑"),
                    resource("DEV-002", "Dell U2723QE 显示器", "办公设备", 20,
                            ResourceStatus.IN_USE, "李娜", "A 座 4 层办公区", "27 英寸 4K 显示器"),
                    resource("NET-001", "核心交换机", "IT 基础设施", 2,
                            ResourceStatus.IN_USE, "王强", "B 座地下一层机房", "办公网络核心交换设备"),
                    resource("SRV-001", "应用服务器", "IT 基础设施", 4,
                            ResourceStatus.MAINTENANCE, "王强", "B 座地下一层机房", "内部应用部署服务器"),
                    resource("MEET-001", "智能投影仪", "会议资源", 6,
                            ResourceStatus.AVAILABLE, "陈静", "A 座 2 层会议室", "支持无线投屏"),
                    resource("MEET-002", "视频会议终端", "会议资源", 3,
                            ResourceStatus.IN_USE, "陈静", "B 座 5 层会议室", "远程视频会议设备"),
                    resource("LIC-001", "设计软件许可证", "软件资源", 30,
                            ResourceStatus.AVAILABLE, "赵敏", "许可管理平台", "年度订阅许可证"),
                    resource("MOB-001", "Android 测试机", "测试设备", 8,
                            ResourceStatus.MAINTENANCE, "刘洋", "A 座 6 层测试区", "移动端兼容性测试设备")));
        };
    }

    private Resource resource(String code, String name, String category, int quantity,
            ResourceStatus status, String owner, String location, String description) {
        Resource resource = new Resource();
        resource.setCode(code);
        resource.setName(name);
        resource.setCategory(category);
        resource.setQuantity(quantity);
        resource.setStatus(status);
        resource.setOwner(owner);
        resource.setLocation(location);
        resource.setDescription(description);
        return resource;
    }
}
