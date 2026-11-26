
package com.example.studentapi.service;

import com.example.studentapi.entity.Student;
import com.example.studentapi.repository.StudentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    @Test
    void shouldCreateStudent() {

        Student student = new Student(
                "John",
                "john@gmail.com"
        );

        when(repository.save(student)).thenReturn(student);

        Student result = service.createStudent(student);

        assertNotNull(result);
        assertEquals("John", result.getName());
        assertEquals("john@gmail.com", result.getEmail());

        verify(repository, times(1)).save(student);
    }

    @Test
    void shouldGetStudentById() {

        Student student = new Student(
                "Sam",
                "sam@gmail.com"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        Student result = service.getStudentById(1L);

        assertEquals("Sam", result.getName());
        assertEquals("sam@gmail.com", result.getEmail());

        verify(repository, times(1)).findById(1L);
    }
}
