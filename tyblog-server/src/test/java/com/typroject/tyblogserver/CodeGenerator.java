package com.typroject.tyblogserver;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Collections;

public class CodeGenerator {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/tyblog_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai";
        String username = "root";
        String password = "123456";  // 改成你的密码

        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> {
                    builder.author("typroject")
                            .outputDir(System.getProperty("user.dir") + "/tyblog-server/src/main/java");
                })
                .packageConfig(builder -> {
                    builder.parent("com.typroject.tyblogserver")
                            .entity("entity")
                            .mapper("mapper")
                            .service("service")
                            .serviceImpl("service.impl")
                            .controller("controller");
                })
                .strategyConfig(builder -> {
                    builder.addInclude("tb_user", "tb_category", "tb_tag", "tb_article", "tb_article_tag", "tb_comment")
                            .addTablePrefix("tb_")  //
                            .entityBuilder()
                            .enableLombok()
                            .logicDeleteColumnName("deleted")
                            .controllerBuilder()
                            .enableRestStyle();
                })
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}