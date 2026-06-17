module team.syndicate.secret.manager {
    requires transitive team.syndicate.entity;

    exports team.syndicate.secret.credential;
    exports team.syndicate.secret.exception.jwt;
    exports team.syndicate.secret.exception.vault;
    exports team.syndicate.secret.manager;
}