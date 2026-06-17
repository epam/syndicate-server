module team.syndicate.management {
    requires m3.cadf;
    requires m3.sdk;
    requires team.syndicate.dao.repository;
    requires transitive team.syndicate.entity;
    requires team.syndicate.utils;
    requires team.syndicate.secret.manager;
    requires team.syndicate.file.manager;
    requires team.syndicate.reporting;

    requires java.net.http;

    // Schedule engine
    requires transitive io.maestro.schedule.engine;
    // Job engine
    requires io.maestro.job.engine;
    // Terraform engine
    requires team.syndicate.terraform.engine;
    // Spring
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    // Logging
    requires org.slf4j;
    // Guava cache
    requires com.google.common;
    // JSON
    requires com.fasterxml.jackson.databind;
    // AWS
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.services.sts;
    // Azure
    requires com.azure.core;
    requires com.azure.identity;
    // Validation
    requires jakarta.annotation;
    requires m3.chef;

    exports team.syndicate.management.agent.client;
    exports team.syndicate.management.agent.response;
    exports team.syndicate.management.application;
    exports team.syndicate.management.audit.cadf.manager;
    exports team.syndicate.management.constant;
    exports team.syndicate.management.conversion;
    exports team.syndicate.management.exception;
    exports team.syndicate.management.exception.api;
    exports team.syndicate.management.extension;
    exports team.syndicate.management.instance;
    exports team.syndicate.management.model;
    exports team.syndicate.management.model.paas;
    exports team.syndicate.management.paas;
    exports team.syndicate.management.paas.util;
    exports team.syndicate.management.reporting;
    exports team.syndicate.management.schedule;
    exports team.syndicate.management.script;
    exports team.syndicate.management.service;
    exports team.syndicate.management.shape;
    exports team.syndicate.management.ssh_key;
    exports team.syndicate.management.tag;
    exports team.syndicate.management.terraform.variable;
    exports team.syndicate.management.volume;
    exports team.syndicate.management.reporting.handler;
}