module team.syndicate.application {

    exports team.syndicate.application.version;

    requires spring.context;
    requires spring.core;
    requires spring.beans;
    requires spring.boot.autoconfigure;
    requires spring.boot;
    requires spring.web;

    requires java.net.http;

    opens team.syndicate.application to spring.beans, spring.context, spring.core, logstash.gelf;
    opens team.syndicate.application.config to spring.beans, spring.context, spring.core;
}