module team.syndicate.core {
    exports team.syndicate.core.model;
    exports team.syndicate.core.service;
    exports team.syndicate.core.vector.service;
    exports team.syndicate.core.vector.model;
    exports team.syndicate.core.vector.request;
    exports team.syndicate.core.annotation;
    exports team.syndicate.core.utils;
    exports team.syndicate.core.processor;
    exports team.syndicate.core.processor.impl;
    exports team.syndicate.core.configuration;
    exports team.syndicate.core.command.exception;
    exports team.syndicate.core.service.notifier;
    exports team.syndicate.core.service.notifier.impl;

    //internal
    requires team.syndicate.terraform.engine;
    requires team.syndicate.integration;
    requires team.syndicate.management;
    requires team.syndicate.utils;
    requires team.syndicate.repository.mongodb;
    requires m3.sdk;

    //logs
    requires org.slf4j;

    //spring
    requires spring.context;
    requires spring.beans;
    requires spring.cloud.aws.sqs;
    requires spring.ai.azure.openai;
    requires spring.ai.core;
    requires spring.web;
    requires spring.data.mongodb;

    //teams
    requires bot.schema;
    requires bot.integration.core;
    requires bot.connector;
    requires bot.builder;
    requires java.net.http;

    //sqs
    requires software.amazon.awssdk.services.sqs;
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.regions;

    //text
    requires org.jsoup;
    requires com.google.common;
    requires org.apache.commons.io;
    requires org.apache.commons.text;
    requires org.apache.commons.lang3;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires spring.data.commons;
    requires spring.boot.autoconfigure;
    requires spring.core;
    requires team.syndicate.secret.manager;
    requires team.syndicate.dao.repository;
    requires org.mongodb.driver.core;
    requires spring.rabbit;
    requires msal4j;

    //emails
    requires jakarta.annotation;
    requires jakarta.activation;
    requires jakarta.mail;
    requires annotations;
    requires team.syndicate.reporting;
    requires org.joda.time;
}