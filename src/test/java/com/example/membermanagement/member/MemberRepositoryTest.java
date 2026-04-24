package com.example.membermanagement.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.persistence.EntityManager;

import com.example.membermanagement.adapter.out.persistence.member.MemberJpaEntity;
import com.example.membermanagement.adapter.out.persistence.member.MemberJpaRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Testcontainers
class MemberRepositoryTest {

    private static final String ENCODED_PASSWORD = "{bcrypt}$2a$10$123456789012345678901uLxYg0lW8i0m6sGQ2Y2c2q7s2Nf4K9eS";

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @Autowired
    private MemberJpaRepository memberRepository;

    @Autowired
    private EntityManager entityManager;

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Test
    void saveMember() {
        MemberJpaEntity savedMember = memberRepository.saveAndFlush(
            new MemberJpaEntity("테스터", "tester@example.com", ENCODED_PASSWORD)
        );

        entityManager.clear();

        MemberJpaEntity foundMember = memberRepository.findById(savedMember.getId())
            .orElseThrow();

        assertThat(foundMember.getId()).isNotNull();
        assertThat(foundMember.getName()).isEqualTo("테스터");
        assertThat(foundMember.getEmail()).isEqualTo("tester@example.com");
        assertThat(foundMember.getEncodedPassword()).isEqualTo(ENCODED_PASSWORD);
        assertThat(foundMember.getRole()).isEqualTo("USER");
        assertThat(foundMember.getStatus()).isEqualTo("ACTIVE");
        assertThat(foundMember.getCreatedAt()).isNotNull();
        assertThat(foundMember.getUpdatedAt()).isNotNull();
    }

    @Test
    void findMemberByEmail() {
        MemberJpaEntity savedMember = memberRepository.saveAndFlush(
            new MemberJpaEntity("조회 사용자", "finder@example.com", ENCODED_PASSWORD)
        );

        entityManager.clear();

        MemberJpaEntity foundMember = memberRepository.findByEmail("finder@example.com")
            .orElseThrow();

        assertThat(foundMember.getId()).isEqualTo(savedMember.getId());
        assertThat(foundMember.getName()).isEqualTo("조회 사용자");
    }

    @Test
    void duplicateEmailRejected() {
        memberRepository.saveAndFlush(
            new MemberJpaEntity("기존 사용자", "duplicate@example.com", ENCODED_PASSWORD)
        );

        DataIntegrityViolationException exception = assertThrows(
            DataIntegrityViolationException.class,
            () -> memberRepository.saveAndFlush(
                new MemberJpaEntity("중복 사용자", "duplicate@example.com", ENCODED_PASSWORD)
            )
        );

        assertThat(NestedExceptionUtils.getMostSpecificCause(exception).getMessage())
            .contains("Duplicate entry")
            .contains("duplicate@example.com");
    }
}
