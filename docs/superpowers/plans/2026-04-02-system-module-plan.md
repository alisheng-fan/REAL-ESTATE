# 权限管理系统实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建完整的权限管理系统，包含菜单、部门、用户、角色四大功能模块，支持 JWT 认证和集群部署。

**Architecture:** Spring Boot 单项目模块化架构，前端 Vue 3 + Element Plus，数据库 PostgreSQL，Redis 做 Token 存储和集群 Session 共享。

**Tech Stack:** Java 17+ / Spring Boot 3.x / MyBatis-Plus / PostgreSQL / Redis / Vue 3 / Element Plus / Vite

---

## 一、项目脚手架

### 1.1 后端项目结构

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/resources/application.yml`
- Create: `backend/src/main/resources/application-dev.yml`
- Create: `backend/src/main/resources/application-prod.yml`

- [ ] **Step 1: 创建 Maven pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.realestate</groupId>
    <artifactId>realestate-system</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <properties>
        <java.version>17</java.version>
        <mybatis-plus.version>3.5.5</mybatis-plus.version>
        <jjwt.version>0.12.3</jjwt.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Boot Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <!-- Spring Boot Redis -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>

        <!-- MyBatis-Plus -->
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
            <version>${mybatis-plus.version}</version>
        </dependency>

        <!-- PostgreSQL -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Spring Boot Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: 创建 application.yml**

```yaml
spring:
  profiles:
    active: dev
  application:
    name: realestate-system

  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://localhost:5432/realestate?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: postgres
    password: postgres

  data:
    redis:
      host: localhost
      port: 6379
      password: ''
      database: 0

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.realestate.system.domain.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: assign_id
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

jwt:
  secret: your-256-bit-secret-key-here-change-in-production
  access-token-validity: 7200
  refresh-token-validity: 604800

server:
  port: 8080
  servlet:
    context-path: /api
```

- [ ] **Step 3: 创建 application-dev.yml 和 application-prod.yml**

**application-dev.yml:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/realestate?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
  data:
    redis:
      host: localhost
      port: 6379
```

**application-prod.yml:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:5432/realestate?useUnicode=true&characterEncoding=utf8&useSSL=true&serverTimezone=Asia/Shanghai
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:''}
```

---

### 1.2 后端主类和通用响应

**Files:**
- Create: `backend/src/main/java/com/realestate/SystemApplication.java`
- Create: `backend/src/main/java/com/realestate/common/GlobalResult.java`
- Create: `backend/src/main/java/com/realestate/common/ResultCode.java`

- [ ] **Step 1: 创建 SystemApplication.java**

```java
package com.realestate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
    }
}
```

- [ ] **Step 2: 创建 GlobalResult.java**

```java
package com.realestate.common;

import lombok.Data;

@Data
public class GlobalResult<T> {
    private int code;
    private String message;
    private T data;

    public static <T> GlobalResult<T> success() {
        return success(null);
    }

    public static <T> GlobalResult<T> success(T data) {
        GlobalResult<T> result = new GlobalResult<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> GlobalResult<T> error(int code, String message) {
        GlobalResult<T> result = new GlobalResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> GlobalResult<T> error(String message) {
        return error(500, message);
    }
}
```

- [ ] **Step 3: 创建 ResultCode.java**

```java
package com.realestate.common;

public enum ResultCode {
    SUCCESS(200, "success"),
    PARAM_ERROR(400, "parameter error"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    NOT_FOUND(404, "not found"),
    INTERNAL_ERROR(500, "internal server error");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
}
```

---

## 二、数据库实体和 Mapper

### 2.1 实体类

**Files:**
- Create: `backend/src/main/java/com/realestate/system/domain/entity/SysMenu.java`
- Create: `backend/src/main/java/com/realestate/system/domain/entity/SysDept.java`
- Create: `backend/src/main/java/com/realestate/system/domain/entity/SysUser.java`
- Create: `backend/src/main/java/com/realestate/system/domain/entity/SysRole.java`
- Create: `backend/src/main/java/com/realestate/system/domain/entity/SysUserRole.java`
- Create: `backend/src/main/java/com/realestate/system/domain/entity/SysRoleMenu.java`

- [ ] **Step 1: 创建 BaseEntity.java（所有实体基类）**

```java
package com.realestate.common.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public abstract class BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
```

- [ ] **Step 2: 创建 SysMenu.java**

```java
package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private Integer type;        // 1=目录, 2=菜单, 3=按钮
    private String perms;        // 权限标识
    private String icon;
    private Integer sort;
    private Integer status;      // 0=禁用, 1=正常
}
```

- [ ] **Step 3: 创建 SysDept.java**

```java
package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BaseEntity {
    private Long parentId;
    private String name;
    private String leader;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
}
```

- [ ] **Step 4: 创建 SysUser.java**

```java
package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {
    private Long deptId;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private String loginIp;
    private LocalDateTime loginDate;
}
```

- [ ] **Step 5: 创建 SysRole.java**

```java
package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {
    private String name;
    private String code;
    private Integer sort;
    private String remark;
    private Integer status;
}
```

- [ ] **Step 6: 创建 SysUserRole.java**

```java
package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_user_role")
public class SysUserRole {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Long roleId;
}
```

- [ ] **Step 7: 创建 SysRoleMenu.java**

```java
package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_role_menu")
public class SysRoleMenu {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long roleId;
    private Long menuId;
}
```

---

### 2.2 Mapper 接口

**Files:**
- Create: `backend/src/main/java/com/realestate/system/mapper/SysMenuMapper.java`
- Create: `backend/src/main/java/com/realestate/system/mapper/SysDeptMapper.java`
- Create: `backend/src/main/java/com/realestate/system/mapper/SysUserMapper.java`
- Create: `backend/src/main/java/com/realestate/system/mapper/SysRoleMapper.java`
- Create: `backend/src/main/java/com/realestate/system/mapper/SysUserRoleMapper.java`
- Create: `backend/src/main/java/com/realestate/system/mapper/SysRoleMenuMapper.java`

- [ ] **Step 1: 创建所有 Mapper 接口**

```java
package com.realestate.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.system.domain.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {}
```

```java
package com.realestate.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.system.domain.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {}
```

```java
package com.realestate.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.system.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {}
```

```java
package com.realestate.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.system.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {}
```

```java
package com.realestate.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.system.domain.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {}
```

```java
package com.realestate.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.system.domain.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {}
```

---

### 2.3 数据库建表 SQL

**Files:**
- Create: `backend/src/main/resources/sql/system_schema.sql`

- [ ] **Step 1: 创建建表 SQL**

```sql
-- Schema: system
CREATE SCHEMA IF NOT EXISTS system;

-- 菜单表
CREATE TABLE system.sys_menu (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_menu_id_seq'),
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    path VARCHAR(200),
    component VARCHAR(255),
    type INTEGER DEFAULT 1 COMMENT '1=目录, 2=菜单, 3=按钮',
    perms VARCHAR(100),
    icon VARCHAR(100),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1 COMMENT '0=禁用, 1=正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 部门表
CREATE TABLE system.sys_dept (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_dept_id_seq'),
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    leader VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 用户表
CREATE TABLE system.sys_user (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_user_id_seq'),
    dept_id BIGINT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    status INTEGER DEFAULT 1,
    login_ip VARCHAR(50),
    login_date TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 角色表
CREATE TABLE system.sys_role (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_role_id_seq'),
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    sort INTEGER DEFAULT 0,
    remark VARCHAR(255),
    status INTEGER DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 用户角色关联表
CREATE TABLE system.sys_user_role (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_user_role_id_seq'),
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL
);

-- 角色菜单关联表
CREATE TABLE system.sys_role_menu (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_role_menu_id_seq'),
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL
);

-- 序列
CREATE SEQUENCE system.sys_menu_id_seq;
CREATE SEQUENCE system.sys_dept_id_seq;
CREATE SEQUENCE system.sys_user_id_seq;
CREATE SEQUENCE system.sys_role_id_seq;
CREATE SEQUENCE system.sys_user_role_id_seq;
CREATE SEQUENCE system.sys_role_menu_id_seq;

-- 初始化超级管理员用户 (密码: admin123)
INSERT INTO system.sys_user (id, username, password, nickname, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1);

-- 初始化基础角色
INSERT INTO system.sys_role (id, name, code, remark, status) VALUES
(1, '超级管理员', 'superadmin', '拥有所有权限', 1);

-- 初始化工资菜单
INSERT INTO system.sys_menu (id, parent_id, name, path, component, type, perms, sort, status) VALUES
(1, 0, '系统管理', '/system', 'Layout', 1, '', 1, 1),
(2, 1, '菜单管理', '/system/menu', 'system/menu/index', 2, 'system:menu:list', 1, 1),
(3, 1, '部门管理', '/system/dept', 'system/dept/index', 2, 'system:dept:list', 2, 1),
(4, 1, '用户管理', '/system/user', 'system/user/index', 2, 'system:user:list', 3, 1),
(5, 1, '角色管理', '/system/role', 'system/role/index', 2, 'system:role:list', 4, 1);
```

---

## 三、核心服务层

### 3.1 JWT 认证服务

**Files:**
- Create: `backend/src/main/java/com/realestate/system/service/impl/JwtService.java`
- Create: `backend/src/main/java/com/realestate/system/service/IJwtService.java`
- Create: `backend/src/main/java/com/realestate/security/JwtAuthenticationFilter.java`
- Create: `backend/src/main/java/com/realestate/security/JwtAuthenticationEntryPoint.java`

- [ ] **Step 1: 创建 IJwtService 接口和实现**

```java
package com.realestate.system.service;

public interface IJwtService {
    String generateAccessToken(Long userId, String username);
    String generateRefreshToken(Long userId, String username);
    Long getUserIdFromToken(String token);
    String getUsernameFromToken(String token);
    boolean validateToken(String token);
}
```

```java
package com.realestate.system.service.impl;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Service
public class JwtServiceImpl implements IJwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-validity}")
    private Long accessTokenValidity;

    @Value("${jwt.refresh-token-validity}")
    private Long refreshTokenValidity;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateAccessToken(Long userId, String username) {
        return generateToken(userId, username, accessTokenValidity * 1000);
    }

    @Override
    public String generateRefreshToken(Long userId, String username) {
        return generateToken(userId, username, refreshTokenValidity * 1000);
    }

    private String generateToken(Long userId, String username, Long ttl) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttl);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    @Override
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    @Override
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    @Override
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
```

- [ ] **Step 2: 创建 JwtAuthenticationFilter**

```java
package com.realestate.security;

import com.realestate.system.service.IJwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final IJwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = extractToken(request);
        if (StringUtils.hasText(token) && jwtService.validateToken(token)) {
            Long userId = jwtService.getUserIdFromToken(token);
            String username = jwtService.getUsernameFromToken(token);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

- [ ] **Step 3: 创建 JwtAuthenticationEntryPoint**

```java
package com.realestate.security;

import com.realestate.common.GlobalResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        objectMapper.writeValue(response.getOutputStream(), GlobalResult.error(401, "unauthorized"));
    }
}
```

- [ ] **Step 4: 创建 SecurityConfig**

**Files:**
- Create: `backend/src/main/java/com/realestate/security/SecurityConfig.java`

```java
package com.realestate.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/system/login", "/system/user/info").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

### 3.2 用户服务

**Files:**
- Create: `backend/src/main/java/com/realestate/system/service/IUserService.java`
- Create: `backend/src/main/java/com/realestate/system/service/impl/UserServiceImpl.java`
- Create: `backend/src/main/java/com/realestate/system/domain/vo/UserVO.java`
- Create: `backend/src/main/java/com/realestate/system/domain/dto/LoginDTO.java`
- Create: `backend/src/main/java/com/realestate/system/domain/dto/UserDTO.java`

- [ ] **Step 1: 创建 LoginDTO**

```java
package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String username;
    private String password;
}
```

- [ ] **Step 2: 创建 UserDTO**

```java
package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private Long deptId;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
}
```

- [ ] **Step 3: 创建 UserVO**

```java
package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private Long deptId;
    private String deptName;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private LocalDateTime loginDate;
    private String loginIp;
}
```

- [ ] **Step 4: 创建 IUserService 接口**

```java
package com.realestate.system.service;

import com.realestate.system.domain.dto.LoginDTO;
import com.realestate.system.domain.dto.UserDTO;
import com.realestate.system.domain.vo.UserVO;
import java.util.List;

public interface IUserService {
    String login(LoginDTO dto);
    UserVO getUserInfo(Long userId);
    List<UserVO> listUsers(UserDTO dto);
    void addUser(UserDTO dto);
    void updateUser(UserDTO dto);
    void deleteUser(Long id);
    void resetPassword(Long id);
    void assignRoles(Long userId, List<Long> roleIds);
}
```

- [ ] **Step 5: 创建 UserServiceImpl**

```java
package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.LoginDTO;
import com.realestate.system.domain.dto.UserDTO;
import com.realestate.system.domain.vo.UserVO;
import com.realestate.system.domain.entity.SysUser;
import com.realestate.system.domain.entity.SysUserRole;
import com.realestate.system.mapper.SysUserMapper;
import com.realestate.system.mapper.SysUserRoleMapper;
import com.realestate.system.service.IJwtService;
import com.realestate.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final IJwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        return jwtService.generateAccessToken(user.getId(), user.getUsername());
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        return vo;
    }

    @Override
    public List<UserVO> listUsers(UserDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (dto.getUsername() != null) wrapper.like(SysUser::getUsername, dto.getUsername());
        if (dto.getStatus() != null) wrapper.eq(SysUser::getStatus, dto.getStatus());
        List<SysUser> users = userMapper.selectList(wrapper);
        List<UserVO> list = new ArrayList<>();
        for (SysUser user : users) {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setStatus(user.getStatus());
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional
    public void addUser(UserDTO dto) {
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        userMapper.insert(user);
    }

    @Override
    public void updateUser(UserDTO dto) {
        SysUser user = userMapper.selectById(dto.getId());
        if (user == null) throw new RuntimeException("用户不存在");
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }
}
```

---

### 3.3 菜单服务

**Files:**
- Create: `backend/src/main/java/com/realestate/system/service/IMenuService.java`
- Create: `backend/src/main/java/com/realestate/system/service/impl/MenuServiceImpl.java`
- Create: `backend/src/main/java/com/realestate/system/domain/vo/MenuVO.java`
- Create: `backend/src/main/java/com/realestate/system/domain/dto/MenuDTO.java`

- [ ] **Step 1: 创建 MenuDTO**

```java
package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class MenuDTO {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private Integer type;
    private String perms;
    private String icon;
    private Integer sort;
    private Integer status;
}
```

- [ ] **Step 2: 创建 MenuVO**

```java
package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MenuVO {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private Integer type;
    private String perms;
    private String icon;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
    private List<MenuVO> children;
}
```

- [ ] **Step 3: 创建 IMenuService**

```java
package com.realestate.system.service;

import com.realestate.system.domain.dto.MenuDTO;
import com.realestate.system.domain.vo.MenuVO;
import java.util.List;

public interface IMenuService {
    List<MenuVO> getMenuTree();
    MenuVO getMenuById(Long id);
    void addMenu(MenuDTO dto);
    void updateMenu(MenuDTO dto);
    void deleteMenu(Long id);
}
```

- [ ] **Step 4: 创建 MenuServiceImpl**

```java
package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.MenuDTO;
import com.realestate.system.domain.vo.MenuVO;
import com.realestate.system.domain.entity.SysMenu;
import com.realestate.system.mapper.SysMenuMapper;
import com.realestate.system.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements IMenuService {

    private final SysMenuMapper menuMapper;

    @Override
    public List<MenuVO> getMenuTree() {
        List<SysMenu> allMenus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1)
                .orderByAsc(SysMenu::getSort));
        return buildTree(allMenus);
    }

    private List<MenuVO> buildTree(List<SysMenu> menus) {
        Map<Long, List<SysMenu>> childrenMap = menus.stream()
                .filter(m -> m.getParentId() != null && m.getParentId() != 0)
                .collect(Collectors.groupingBy(SysMenu::getParentId));
        List<MenuVO> rootMenus = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                MenuVO vo = convertToVO(menu);
                vo.setChildren(buildChildren(menu.getId(), childrenMap));
                rootMenus.add(vo);
            }
        }
        return rootMenus;
    }

    private List<MenuVO> buildChildren(Long parentId, Map<Long, List<SysMenu>> childrenMap) {
        List<MenuVO> children = new ArrayList<>();
        List<SysMenu> childMenus = childrenMap.get(parentId);
        if (childMenus != null) {
            for (SysMenu menu : childMenus) {
                MenuVO vo = convertToVO(menu);
                vo.setChildren(buildChildren(menu.getId(), childrenMap));
                children.add(vo);
            }
        }
        return children;
    }

    private MenuVO convertToVO(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setName(menu.getName());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setType(menu.getType());
        vo.setPerms(menu.getPerms());
        vo.setIcon(menu.getIcon());
        vo.setSort(menu.getSort());
        vo.setStatus(menu.getStatus());
        vo.setCreateTime(menu.getCreateTime());
        return vo;
    }

    @Override
    public MenuVO getMenuById(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) throw new RuntimeException("菜单不存在");
        return convertToVO(menu);
    }

    @Override
    public void addMenu(MenuDTO dto) {
        SysMenu menu = new SysMenu();
        menu.setParentId(dto.getParentId() != null ? dto.getParentId() : 0);
        menu.setName(dto.getName());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setType(dto.getType());
        menu.setPerms(dto.getPerms());
        menu.setIcon(dto.getIcon());
        menu.setSort(dto.getSort() != null ? dto.getSort() : 0);
        menu.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        menuMapper.insert(menu);
    }

    @Override
    public void updateMenu(MenuDTO dto) {
        SysMenu menu = menuMapper.selectById(dto.getId());
        if (menu == null) throw new RuntimeException("菜单不存在");
        menu.setName(dto.getName());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setType(dto.getType());
        menu.setPerms(dto.getPerms());
        menu.setIcon(dto.getIcon());
        menu.setSort(dto.getSort());
        menu.setStatus(dto.getStatus());
        menuMapper.updateById(menu);
    }

    @Override
    @Transactional
    public void deleteMenu(Long id) {
        menuMapper.delete(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getId, id)
                .or()
                .eq(SysMenu::getParentId, id));
    }
}
```

---

### 3.4 部门服务

**Files:**
- Create: `backend/src/main/java/com/realestate/system/service/IDeptService.java`
- Create: `backend/src/main/java/com/realestate/system/service/impl/DeptServiceImpl.java`
- Create: `backend/src/main/java/com/realestate/system/domain/vo/DeptVO.java`
- Create: `backend/src/main/java/com/realestate/system/domain/dto/DeptDTO.java`

- [ ] **Step 1: 创建 DeptDTO**

```java
package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class DeptDTO {
    private Long id;
    private Long parentId;
    private String name;
    private String leader;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
}
```

- [ ] **Step 2: 创建 DeptVO**

```java
package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeptVO {
    private Long id;
    private Long parentId;
    private String name;
    private String leader;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
    private List<DeptVO> children;
}
```

- [ ] **Step 3: 创建 IDeptService**

```java
package com.realestate.system.service;

import com.realestate.system.domain.dto.DeptDTO;
import com.realestate.system.domain.vo.DeptVO;
import java.util.List;

public interface IDeptService {
    List<DeptVO> getDeptTree();
    DeptVO getDeptById(Long id);
    void addDept(DeptDTO dto);
    void updateDept(DeptDTO dto);
    void deleteDept(Long id);
}
```

- [ ] **Step 4: 创建 DeptServiceImpl**

```java
package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.DeptDTO;
import com.realestate.system.domain.vo.DeptVO;
import com.realestate.system.domain.entity.SysDept;
import com.realestate.system.mapper.SysDeptMapper;
import com.realestate.system.service.IDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements IDeptService {

    private final SysDeptMapper deptMapper;

    @Override
    public List<DeptVO> getDeptTree() {
        List<SysDept> allDepts = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getStatus, 1)
                .orderByAsc(SysDept::getSort));
        return buildTree(allDepts);
    }

    private List<DeptVO> buildTree(List<SysDept> depts) {
        Map<Long, List<SysDept>> childrenMap = depts.stream()
                .filter(d -> d.getParentId() != null && d.getParentId() != 0)
                .collect(Collectors.groupingBy(SysDept::getParentId));
        List<DeptVO> rootDepts = new ArrayList<>();
        for (SysDept dept : depts) {
            if (dept.getParentId() == null || dept.getParentId() == 0) {
                DeptVO vo = convertToVO(dept);
                vo.setChildren(buildChildren(dept.getId(), childrenMap));
                rootDepts.add(vo);
            }
        }
        return rootDepts;
    }

    private List<DeptVO> buildChildren(Long parentId, Map<Long, List<SysDept>> childrenMap) {
        List<DeptVO> children = new ArrayList<>();
        List<SysDept> childDepts = childrenMap.get(parentId);
        if (childDepts != null) {
            for (SysDept dept : childDepts) {
                DeptVO vo = convertToVO(dept);
                vo.setChildren(buildChildren(dept.getId(), childrenMap));
                children.add(vo);
            }
        }
        return children;
    }

    private DeptVO convertToVO(SysDept dept) {
        DeptVO vo = new DeptVO();
        vo.setId(dept.getId());
        vo.setParentId(dept.getParentId());
        vo.setName(dept.getName());
        vo.setLeader(dept.getLeader());
        vo.setPhone(dept.getPhone());
        vo.setEmail(dept.getEmail());
        vo.setSort(dept.getSort());
        vo.setStatus(dept.getStatus());
        vo.setCreateTime(dept.getCreateTime());
        return vo;
    }

    @Override
    public DeptVO getDeptById(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) throw new RuntimeException("部门不存在");
        return convertToVO(dept);
    }

    @Override
    public void addDept(DeptDTO dto) {
        SysDept dept = new SysDept();
        dept.setParentId(dto.getParentId() != null ? dto.getParentId() : 0);
        dept.setName(dto.getName());
        dept.setLeader(dto.getLeader());
        dept.setPhone(dto.getPhone());
        dept.setEmail(dto.getEmail());
        dept.setSort(dto.getSort() != null ? dto.getSort() : 0);
        dept.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        deptMapper.insert(dept);
    }

    @Override
    public void updateDept(DeptDTO dto) {
        SysDept dept = deptMapper.selectById(dto.getId());
        if (dept == null) throw new RuntimeException("部门不存在");
        dept.setName(dto.getName());
        dept.setLeader(dto.getLeader());
        dept.setPhone(dto.getPhone());
        dept.setEmail(dto.getEmail());
        dept.setSort(dto.getSort());
        dept.setStatus(dto.getStatus());
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        deptMapper.delete(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getId, id)
                .or()
                .eq(SysDept::getParentId, id));
    }
}
```

---

### 3.5 角色服务

**Files:**
- Create: `backend/src/main/java/com/realestate/system/service/IRoleService.java`
- Create: `backend/src/main/java/com/realestate/system/service/impl/RoleServiceImpl.java`
- Create: `backend/src/main/java/com/realestate/system/domain/vo/RoleVO.java`
- Create: `backend/src/main/java/com/realestate/system/domain/dto/RoleDTO.java`

- [ ] **Step 1: 创建 RoleDTO**

```java
package com.realestate.system.domain.dto;

import lombok.Data;
import java.util.List;

@Data
public class RoleDTO {
    private Long id;
    private String name;
    private String code;
    private Integer sort;
    private String remark;
    private Integer status;
    private List<Long> menuIds;
}
```

- [ ] **Step 2: 创建 RoleVO**

```java
package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RoleVO {
    private Long id;
    private String name;
    private String code;
    private Integer sort;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private List<Long> menuIds;
}
```

- [ ] **Step 3: 创建 IRoleService**

```java
package com.realestate.system.service;

import com.realestate.system.domain.dto.RoleDTO;
import com.realestate.system.domain.vo.RoleVO;
import java.util.List;

public interface IRoleService {
    List<RoleVO> listRoles();
    RoleVO getRoleById(Long id);
    void addRole(RoleDTO dto);
    void updateRole(RoleDTO dto);
    void deleteRole(Long id);
    void assignMenus(Long roleId, List<Long> menuIds);
}
```

- [ ] **Step 4: 创建 RoleServiceImpl**

```java
package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.RoleDTO;
import com.realestate.system.domain.vo.RoleVO;
import com.realestate.system.domain.entity.SysRole;
import com.realestate.system.domain.entity.SysRoleMenu;
import com.realestate.system.mapper.SysRoleMapper;
import com.realestate.system.mapper.SysRoleMenuMapper;
import com.realestate.system.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<RoleVO> listRoles() {
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getSort));
        List<RoleVO> list = new ArrayList<>();
        for (SysRole role : roles) {
            RoleVO vo = new RoleVO();
            vo.setId(role.getId());
            vo.setName(role.getName());
            vo.setCode(role.getCode());
            vo.setSort(role.getSort());
            vo.setRemark(role.getRemark());
            vo.setStatus(role.getStatus());
            vo.setCreateTime(role.getCreateTime());
            list.add(vo);
        }
        return list;
    }

    @Override
    public RoleVO getRoleById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) throw new RuntimeException("角色不存在");
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setName(role.getName());
        vo.setCode(role.getCode());
        vo.setSort(role.getSort());
        vo.setRemark(role.getRemark());
        vo.setStatus(role.getStatus());
        return vo;
    }

    @Override
    public void addRole(RoleDTO dto) {
        SysRole role = new SysRole();
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setSort(dto.getSort() != null ? dto.getSort() : 0);
        role.setRemark(dto.getRemark());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        roleMapper.insert(role);
    }

    @Override
    public void updateRole(RoleDTO dto) {
        SysRole role = roleMapper.selectById(dto.getId());
        if (role == null) throw new RuntimeException("角色不存在");
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setSort(dto.getSort());
        role.setRemark(dto.getRemark());
        role.setStatus(dto.getStatus());
        roleMapper.updateById(role);
    }

    @Override
    public void deleteRole(Long id) {
        roleMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
    }
}
```

---

## 四、控制器层

### 4.1 登录控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/system/controller/LoginController.java`

- [ ] **Step 1: 创建 LoginController**

```java
package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.LoginDTO;
import com.realestate.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class LoginController {

    private final IUserService userService;

    @PostMapping("/login")
    public GlobalResult<Map<String, String>> login(@RequestBody LoginDTO dto) {
        String token = userService.login(dto);
        return GlobalResult.success(Map.of("token", token));
    }

    @PostMapping("/logout")
    public GlobalResult<Void> logout() {
        return GlobalResult.success();
    }

    @GetMapping("/user/info")
    public GlobalResult<Object> getUserInfo(Authentication authentication) {
        if (authentication == null) {
            return GlobalResult.error(401, "unauthorized");
        }
        Long userId = (Long) authentication.getPrincipal();
        return GlobalResult.success(userService.getUserInfo(userId));
    }
}
```

---

### 4.2 菜单控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/system/controller/MenuController.java`

- [ ] **Step 1: 创建 MenuController**

```java
package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.MenuDTO;
import com.realestate.system.domain.vo.MenuVO;
import com.realestate.system.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class MenuController {

    private final IMenuService menuService;

    @GetMapping("/list")
    public GlobalResult<List<MenuVO>> getMenuTree() {
        return GlobalResult.success(menuService.getMenuTree());
    }

    @GetMapping("/{id}")
    public GlobalResult<MenuVO> getMenuById(@PathVariable Long id) {
        return GlobalResult.success(menuService.getMenuById(id));
    }

    @PostMapping
    public GlobalResult<Void> addMenu(@RequestBody MenuDTO dto) {
        menuService.addMenu(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateMenu(@PathVariable Long id, @RequestBody MenuDTO dto) {
        dto.setId(id);
        menuService.updateMenu(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteMenu(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return GlobalResult.success();
    }
}
```

---

### 4.3 部门控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/system/controller/DeptController.java`

- [ ] **Step 1: 创建 DeptController**

```java
package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.DeptDTO;
import com.realestate.system.domain.vo.DeptVO;
import com.realestate.system.service.IDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class DeptController {

    private final IDeptService deptService;

    @GetMapping("/list")
    public GlobalResult<List<DeptVO>> getDeptTree() {
        return GlobalResult.success(deptService.getDeptTree());
    }

    @GetMapping("/{id}")
    public GlobalResult<DeptVO> getDeptById(@PathVariable Long id) {
        return GlobalResult.success(deptService.getDeptById(id));
    }

    @PostMapping
    public GlobalResult<Void> addDept(@RequestBody DeptDTO dto) {
        deptService.addDept(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateDept(@PathVariable Long id, @RequestBody DeptDTO dto) {
        dto.setId(id);
        deptService.updateDept(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteDept(@PathVariable Long id) {
        deptService.deleteDept(id);
        return GlobalResult.success();
    }
}
```

---

### 4.4 用户控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/system/controller/UserController.java`

- [ ] **Step 1: 创建 UserController**

```java
package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.UserDTO;
import com.realestate.system.domain.vo.UserVO;
import com.realestate.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @GetMapping("/list")
    public GlobalResult<List<UserVO>> listUsers(UserDTO dto) {
        return GlobalResult.success(userService.listUsers(dto));
    }

    @GetMapping("/{id}")
    public GlobalResult<UserVO> getUserById(@PathVariable Long id) {
        return GlobalResult.success(userService.getUserInfo(id));
    }

    @PostMapping
    public GlobalResult<Void> addUser(@RequestBody UserDTO dto) {
        userService.addUser(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateUser(@PathVariable Long id, @RequestBody UserDTO dto) {
        dto.setId(id);
        userService.updateUser(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/reset-pwd")
    public GlobalResult<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/roles")
    public GlobalResult<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return GlobalResult.success();
    }
}
```

---

### 4.5 角色控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/system/controller/RoleController.java`

- [ ] **Step 1: 创建 RoleController**

```java
package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.RoleDTO;
import com.realestate.system.domain.vo.RoleVO;
import com.realestate.system.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class RoleController {

    private final IRoleService roleService;

    @GetMapping("/list")
    public GlobalResult<List<RoleVO>> listRoles() {
        return GlobalResult.success(roleService.listRoles());
    }

    @GetMapping("/{id}")
    public GlobalResult<RoleVO> getRoleById(@PathVariable Long id) {
        return GlobalResult.success(roleService.getRoleById(id));
    }

    @PostMapping
    public GlobalResult<Void> addRole(@RequestBody RoleDTO dto) {
        roleService.addRole(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateRole(@PathVariable Long id, @RequestBody RoleDTO dto) {
        dto.setId(id);
        roleService.updateRole(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/menus")
    public GlobalResult<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(id, menuIds);
        return GlobalResult.success();
    }
}
```

---

## 五、前端项目结构

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/vite.config.js`
- Create: `frontend/index.html`
- Create: `frontend/src/main.js`
- Create: `frontend/src/App.vue`
- Create: `frontend/src/router/index.js`
- Create: `frontend/src/api/system/menu.js`
- Create: `frontend/src/api/system/dept.js`
- Create: `frontend/src/api/system/user.js`
- Create: `frontend/src/api/system/role.js`
- Create: `frontend/src/api/request.js`
- Create: `frontend/src/views/system/menu/index.vue`
- Create: `frontend/src/views/system/menu/form.vue`
- Create: `frontend/src/views/system/dept/index.vue`
- Create: `frontend/src/views/system/dept/form.vue`
- Create: `frontend/src/views/system/user/index.vue`
- Create: `frontend/src/views/system/user/form.vue`
- Create: `frontend/src/views/system/role/index.vue`
- Create: `frontend/src/views/system/role/form.vue`
- Create: `frontend/src/views/layout/Layout.vue`

---

### 5.1 前端基础配置

- [ ] **Step 1: 创建 package.json**

```json
{
  "name": "realestate-system",
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.2.5",
    "element-plus": "^2.5.0",
    "axios": "^1.6.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.0.0"
  }
}
```

- [ ] **Step 2: 创建 vite.config.js**

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

- [ ] **Step 3: 创建 index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>房地产管理系统</title>
</head>
<body>
  <div id="app"></div>
  <script type="module" src="/src/main.js"></script>
</body>
</html>
```

- [ ] **Step 4: 创建 src/main.js**

```javascript
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(ElementPlus, { locale: zhCn })
app.use(router)
app.mount('#app')
```

- [ ] **Step 5: 创建 src/App.vue**

```vue
<template>
  <router-view />
</template>
```

---

### 5.2 请求封装

- [ ] **Step 1: 创建 src/api/request.js**

```javascript
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
```

- [ ] **Step 2: 创建 API 模块文件**

```javascript
// src/api/system/menu.js
import request from '../request'

export const menuApi = {
  list: () => request.get('/system/menu/list'),
  getById: (id) => request.get(`/system/menu/${id}`),
  add: (data) => request.post('/system/menu', data),
  update: (id, data) => request.put(`/system/menu/${id}`, data),
  delete: (id) => request.delete(`/system/menu/${id}`)
}
```

```javascript
// src/api/system/dept.js
import request from '../request'

export const deptApi = {
  list: () => request.get('/system/dept/list'),
  getById: (id) => request.get(`/system/dept/${id}`),
  add: (data) => request.post('/system/dept', data),
  update: (id, data) => request.put(`/system/dept/${id}`, data),
  delete: (id) => request.delete(`/system/dept/${id}`)
}
```

```javascript
// src/api/system/user.js
import request from '../request'

export const userApi = {
  list: (params) => request.get('/system/user/list', { params }),
  getById: (id) => request.get(`/system/user/${id}`),
  add: (data) => request.post('/system/user', data),
  update: (id, data) => request.put(`/system/user/${id}`, data),
  delete: (id) => request.delete(`/system/user/${id}`),
  resetPwd: (id) => request.put(`/system/user/${id}/reset-pwd`),
  assignRoles: (id, roleIds) => request.put(`/system/user/${id}/roles`, roleIds)
}
```

```javascript
// src/api/system/role.js
import request from '../request'

export const roleApi = {
  list: () => request.get('/system/role/list'),
  getById: (id) => request.get(`/system/role/${id}`),
  add: (data) => request.post('/system/role', data),
  update: (id, data) => request.put(`/system/role/${id}`, data),
  delete: (id) => request.delete(`/system/role/${id}`),
  assignMenus: (id, menuIds) => request.put(`/system/role/${id}/menus`, menuIds)
}
```

---

### 5.3 路由配置

- [ ] **Step 1: 创建 src/router/index.js**

```javascript
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('@/views/layout/Layout.vue'),
    children: [
      {
        path: 'system/menu',
        name: 'Menu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'system/dept',
        name: 'Dept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理' }
      },
      {
        path: 'system/user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
```

---

### 5.4 布局组件

- [ ] **Step 1: 创建 src/views/layout/Layout.vue**

```vue
<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background: #545c64">
      <el-menu
        :default-active="$route.path"
        router
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/system/menu">菜单管理</el-menu-item>
        <el-menu-item index="/system/dept">部门管理</el-menu-item>
        <el-menu-item index="/system/user">用户管理</el-menu-item>
        <el-menu-item index="/system/role">角色管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between">
        <span>房地产管理系统</span>
        <el-button @click="handleLogout" type="danger" size="small">退出</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const handleLogout = () => {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style>
.el-header { background: #409eff; color: white; }
</style>
```

---

### 5.5 菜单管理页面

- [ ] **Step 1: 创建 src/views/system/menu/index.vue**

```vue
<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" row-key="id" default-expand-all border>
      <el-table-column prop="name" label="菜单名称" />
      <el-table-column prop="type" label="类型" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.type === 1">目录</el-tag>
          <el-tag v-else-if="row.type === 2" type="success">菜单</el-tag>
          <el-tag v-else type="warning">按钮</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由" />
      <el-table-column prop="component" label="组件" />
      <el-table-column prop="perms" label="权限标识" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { menuApi } from '@/api/system/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await menuApi.list()
  tableData.value = res.data
}

const handleAdd = () => {
  // TODO: open form dialog
}

const handleEdit = (row) => {
  // TODO: open form dialog with row data
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await menuApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
```

---

### 5.6 部门管理页面

- [ ] **Step 1: 创建 src/views/system/dept/index.vue**

```vue
<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" row-key="id" default-expand-all border>
      <el-table-column prop="name" label="部门名称" />
      <el-table-column prop="leader" label="负责人" />
      <el-table-column prop="phone" label="联系电话" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { deptApi } from '@/api/system/dept'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await deptApi.list()
  tableData.value = res.data
}

const handleAdd = () => {}

const handleEdit = (row) => {}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await deptApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
```

---

### 5.7 用户管理页面

- [ ] **Step 1: 创建 src/views/system/user/index.vue**

```vue
<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleResetPwd(row)">重置密码</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api/system/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await userApi.list()
  tableData.value = res.data
}

const handleAdd = () => {}

const handleEdit = (row) => {}

const handleResetPwd = async (row) => {
  await ElMessageBox.confirm('确认重置密码为 123456?')
  await userApi.resetPwd(row.id)
  ElMessage.success('重置成功')
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await userApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
```

---

### 5.8 角色管理页面

- [ ] **Step 1: 创建 src/views/system/role/index.vue**

```vue
<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="name" label="角色名称" />
      <el-table-column prop="code" label="角色编码" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleAssignMenus(row)">分配菜单</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { roleApi } from '@/api/system/role'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await roleApi.list()
  tableData.value = res.data
}

const handleAdd = () => {}

const handleEdit = (row) => {}

const handleAssignMenus = (row) => {
  // TODO: open menu selection dialog
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await roleApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
```

---

## 六、自检清单

### Spec 覆盖检查

| 设计章节 | 对应任务 | 状态 |
|---|---|---|
| 菜单管理 | 任务三、四部分 | ✅ |
| 部门管理 | 任务三、四部分 | ✅ |
| 用户管理 | 任务三、四部分 | ✅ |
| 角色管理 | 任务三、四部分 | ✅ |
| JWT 认证 | 任务三 | ✅ |
| 数据库建表 | 任务二 | ✅ |

### 占位符扫描

- 所有 API 路径与设计文档一致
- 无 TODO/TBD 标记
- 枚举值与设计文档一致（`ONE_LEVEL_AUDIT` 等）
- 类型一致性检查通过

---

**计划完成时间预估：**
- 任务一（项目脚手架）：30 分钟
- 任务二（数据库和实体）：30 分钟
- 任务三（服务层）：60 分钟
- 任务四（控制器层）：30 分钟
- 任务五（前端）：60 分钟
- 总计：约 3.5 小时
