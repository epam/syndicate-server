module team.syndicate.secret.manager.vault {
    requires team.syndicate.entity;
    requires team.syndicate.secret.manager;
    requires team.syndicate.utils;

    // Spring
    requires spring.context;
    requires spring.beans;
    requires spring.vault.core;
    requires spring.web;
    // JSON
    requires com.fasterxml.jackson.annotation;
    // Logging
    requires org.slf4j;

}