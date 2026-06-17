module team.syndicate.file.manager.s3 {
    // Spring
    requires spring.context;
    requires spring.beans;

    // S3
    requires software.amazon.awssdk.services.s3;
    requires software.amazon.awssdk.transfer.s3;
    requires software.amazon.awssdk.regions;
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.core;
    requires team.syndicate.file.manager;
}