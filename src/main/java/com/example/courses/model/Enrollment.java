    package com.example.courses.model;

    import jakarta.persistence.Entity;
    import jakarta.persistence.GeneratedValue;
    import jakarta.persistence.GenerationType;
    import jakarta.persistence.Id;
    import jakarta.persistence.JoinColumn;
    import jakarta.persistence.ManyToOne;
    import jakarta.persistence.Table;

    import java.time.LocalDate;

    @Entity
    @Table(name = "enrollments")
    public class Enrollment {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "course_id")
        private Course course;

        @ManyToOne
        @JoinColumn(name = "student_id")
        private Student student;

        private LocalDate enrolledOn;
        private int progress;

        protected Enrollment() {
        }

        public Enrollment(Course course, Student student, LocalDate enrolledOn, int progress) {
            this.course = course;
            this.student = student;
            this.enrolledOn = enrolledOn;
            this.progress = progress;
        }

        public Long getId() { return id; }
        public Course getCourse() { return course; }
        public Student getStudent() { return student; }
        public LocalDate getEnrolledOn() { return enrolledOn; }
        public int getProgress() { return progress; }

        public void setProgress(int progress) { this.progress = progress; }
    }
