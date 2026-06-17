module team.syndicate.entity {
    requires team.syndicate.utils;
    requires io.maestro.job.engine;
    requires io.maestro.schedule.engine;
    requires team.syndicate.terraform.engine;

    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.databind;
    requires spring.data.mongodb;
    requires spring.data.commons;
    requires jakarta.validation;

    exports team.syndicate.entity.db.agent;
    exports team.syndicate.entity.db.application;
    exports team.syndicate.entity.db.auth;
    exports team.syndicate.entity.db.course;
    exports team.syndicate.entity.db.customer;
    exports team.syndicate.entity.db.extension;
    exports team.syndicate.entity.db.file;
    exports team.syndicate.entity.db.image;
    exports team.syndicate.entity.db.instance;
    exports team.syndicate.entity.db.job;
    exports team.syndicate.entity.db.lock;
    exports team.syndicate.entity.db.paas;
    exports team.syndicate.entity.db.parent;
    exports team.syndicate.entity.db.permission;
    exports team.syndicate.entity.db.region;
    exports team.syndicate.entity.db.reporting;
    exports team.syndicate.entity.db.schedule;
    exports team.syndicate.entity.db.setting;
    exports team.syndicate.entity.db.ssh_key;
    exports team.syndicate.entity.db.tenant;
    exports team.syndicate.entity.db.terraform;
    exports team.syndicate.entity.db.user;
    exports team.syndicate.entity.db;

    exports team.syndicate.entity.agent;
    exports team.syndicate.entity.application;
    exports team.syndicate.entity.cadf;
    exports team.syndicate.entity.cadf.extension;
    exports team.syndicate.entity.instance;
    exports team.syndicate.entity.paas;
    exports team.syndicate.entity.paas.params;
    exports team.syndicate.entity.reporting;
    exports team.syndicate.entity.reporting.params;
    exports team.syndicate.entity.schedule;
    exports team.syndicate.entity.schedule.params;
    exports team.syndicate.entity.script;
    exports team.syndicate.entity.script.params;
    exports team.syndicate.entity.security;
    exports team.syndicate.entity.ssh_key;
    exports team.syndicate.entity.ssh_key.params;
    exports team.syndicate.entity.tag;
    exports team.syndicate.entity.tag.params;
    exports team.syndicate.entity.terraform;
    exports team.syndicate.entity.user;
}