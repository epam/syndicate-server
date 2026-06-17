module team.syndicate.utils {
    // JSON
    requires transitive com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.joda;
    // Validation
    requires jakarta.validation;
    requires org.hibernate.validator;

    exports team.syndicate.utils;
}