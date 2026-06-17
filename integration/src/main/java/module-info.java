module team.syndicate.integration {
    requires m3.sdk;
    requires m3.cadf;
    requires team.syndicate.utils;
    requires team.syndicate.management;
    requires team.syndicate.secret.manager;
    requires team.syndicate.file.manager;
    requires team.syndicate.terraform.engine;
    requires team.syndicate.entity;

    // Spring
    requires spring.web;
    requires spring.beans;
    requires spring.context;
    requires spring.core;
    // Spring Security
    requires spring.security.config;
    requires spring.security.web;
    requires spring.security.core;
    requires spring.security.crypto;
    requires org.apache.tomcat.embed.core;
    // RabbitMQ
    requires spring.amqp;
    requires spring.rabbit;
    requires spring.messaging;
    // Logging
    requires org.slf4j;
    // JSON
    requires com.fasterxml.jackson.databind;
    // HTTP
    requires java.net.http;
    // String substitutor for MS Teams templating
    requires org.apache.commons.text;
    // Validation
    requires jakarta.validation;
    requires com.rabbitmq.client;

    exports team.syndicate.integration.component.context;
    exports team.syndicate.integration.processor.impl.instance;
    exports team.syndicate.integration.processor.impl.image;
    exports team.syndicate.integration.processor;
    exports team.syndicate.integration.component.msteams;
    exports team.syndicate.integration.processor.impl;
    exports team.syndicate.integration.processor.impl.admin.executor;
    exports team.syndicate.integration.processor.impl.admin.action;
    exports team.syndicate.integration.processor.impl.admin;
}