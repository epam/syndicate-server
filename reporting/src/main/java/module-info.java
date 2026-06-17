module team.syndicate.reporting {
    requires team.syndicate.file.manager;
    requires team.syndicate.secret.manager;
    requires team.syndicate.entity;
    requires team.syndicate.utils;
    requires freemarker;

    // Spring
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    // Guava cache
    requires com.google.common;
    // AWS
    requires software.amazon.awssdk.services.ses;
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.regions;
    requires software.amazon.awssdk.services.sqs;
    requires software.amazon.awssdk.services.s3;
    requires org.checkerframework.checker.qual;
    requires software.amazon.awssdk.awscore;
    requires spring.cloud.aws.sqs;
    requires org.slf4j;
    requires com.fasterxml.jackson.annotation;
    requires software.amazon.awssdk.core;
    requires com.fasterxml.jackson.databind;
    requires spring.boot;
    //emails
    requires jakarta.mail;
    requires jakarta.annotation;
    requires jakarta.activation;
    requires org.jsoup;
    requires org.apache.commons.lang3;
    requires spring.aop;
    requires org.apache.commons.text;


    exports team.syndicate.reporting.exception;
    exports team.syndicate.reporting.model;
    exports team.syndicate.reporting.rendering;
    exports team.syndicate.reporting.sender;
    exports team.syndicate.reporting.storage;
    exports team.syndicate.reporting.client;
    exports team.syndicate.reporting.handler;
    exports team.syndicate.reporting.service;
    exports team.syndicate.reporting.listener;
    exports team.syndicate.reporting.policy;
}