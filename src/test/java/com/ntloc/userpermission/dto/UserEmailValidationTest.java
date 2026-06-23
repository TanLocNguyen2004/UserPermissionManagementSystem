package com.ntloc.userpermission.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Pattern;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UserEmailValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void createRequestRejectsDomainWithoutDot() {
        UserCreateRequest request = validCreateRequest();
        request.setEmail("user04@example");

        assertThat(emailViolations(request)).anyMatch(UserEmailValidationTest::isPatternViolation);
    }

    @Test
    void createRequestAcceptsDomainWithDot() {
        UserCreateRequest request = validCreateRequest();
        request.setEmail("user04@example.com");

        assertThat(emailViolations(request)).isEmpty();
    }

    @Test
    void updateRequestRejectsDomainWithoutDot() {
        UserUpdateRequest request = validUpdateRequest();
        request.setEmail("user04@example");

        assertThat(emailViolations(request)).anyMatch(UserEmailValidationTest::isPatternViolation);
    }

    private static UserCreateRequest validCreateRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUserId("user04");
        request.setEmail("user04@example.com");
        request.setFullName("Nguyen Tan Dat");
        request.setPassword("secret1");
        return request;
    }

    private static UserUpdateRequest validUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setUserId("user04");
        request.setEmail("user04@example.com");
        request.setFullName("Nguyen Tan Dat");
        return request;
    }

    private static <T> Set<ConstraintViolation<T>> emailViolations(T request) {
        return validator.validateProperty(request, "email");
    }

    private static boolean isPatternViolation(ConstraintViolation<?> violation) {
        return violation.getConstraintDescriptor().getAnnotation().annotationType().equals(Pattern.class);
    }
}
