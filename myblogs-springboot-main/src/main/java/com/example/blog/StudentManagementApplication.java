package com.example.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class StudentManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudentManagementApplication.class, args);
	}

}

enum StudentStatus {
	ACTIVE,
	INACTIVE,
	GRADUATED,
	SUSPENDED
}

@Entity
@Table(name = "students")
class Student {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String firstName;
	private String lastName;
	private String email;
	private String major;
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate enrollmentDate;
	private Integer graduationYear;
	private BigDecimal gpa;
	private Boolean active;
	private Double attendanceRate;
	@Enumerated(EnumType.STRING)
	private StudentStatus status;

	Student() {}

	Student(String firstName, String lastName, String email, String major, LocalDate enrollmentDate,
		Integer graduationYear, BigDecimal gpa, Boolean active, Double attendanceRate, StudentStatus status) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.major = major;
		this.enrollmentDate = enrollmentDate;
		this.graduationYear = graduationYear;
		this.gpa = gpa;
		this.active = active;
		this.attendanceRate = attendanceRate;
		this.status = status;
	}

	public Long getId() {
		return id;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public String getEmail() {
		return email;
	}

	public String getMajor() {
		return major;
	}

	public LocalDate getEnrollmentDate() {
		return enrollmentDate;
	}

	public Integer getGraduationYear() {
		return graduationYear;
	}

	public BigDecimal getGpa() {
		return gpa;
	}

	public Boolean getActive() {
		return active;
	}

	public Double getAttendanceRate() {
		return attendanceRate;
	}

	public StudentStatus getStatus() {
		return status;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public void setMajor(String major) {
		this.major = major;
	}

	public void setEnrollmentDate(LocalDate enrollmentDate) {
		this.enrollmentDate = enrollmentDate;
	}

	public void setGraduationYear(Integer graduationYear) {
		this.graduationYear = graduationYear;
	}

	public void setGpa(BigDecimal gpa) {
		this.gpa = gpa;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public void setAttendanceRate(Double attendanceRate) {
		this.attendanceRate = attendanceRate;
	}

	public void setStatus(StudentStatus status) {
		this.status = status;
	}
}

interface StudentRepository extends JpaRepository<Student, Long> {
}

@Controller
@RequestMapping()
class StudentController {

	private final StudentRepository studentRepository;

	public StudentController(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	@GetMapping("/")
	public String home(Model model) {
		List<Student> students = studentRepository.findAll();
		model.addAttribute("students", students);
		return "home";
	}

	@GetMapping("/student-create")
	public String studentCreate(Model model) {
		Student student = new Student();
		model.addAttribute("student", student);
		model.addAttribute("formAction", "/student-create");
		model.addAttribute("formTitle", "Create Student");
		model.addAttribute("submitLabel", "Save Student");
		model.addAttribute("statuses", StudentStatus.values());
		return "blog-create";
	}

	@PostMapping("/student-create")
	public String createStudent(Student student) {
		studentRepository.save(student);
		return "redirect:/";
	}

	@GetMapping("/student-view/{id}")
	public String studentView(@PathVariable("id") Long id, Model model) {
		Student student = studentRepository.findById(id).orElse(null);
		if (student == null) {
			return "redirect:/";
		}
		model.addAttribute("student", student);
		return "blog-view";
	}

	@GetMapping("/student-edit/{id}")
	public String studentEdit(@PathVariable("id") Long id, Model model) {
		Student student = studentRepository.findById(id).orElse(null);
		if (student == null) {
			return "redirect:/";
		}
		model.addAttribute("student", student);
		model.addAttribute("formAction", "/student-edit/" + id);
		model.addAttribute("formTitle", "Edit Student");
		model.addAttribute("submitLabel", "Update Student");
		model.addAttribute("statuses", StudentStatus.values());
		return "blog-create";
	}

	@PostMapping("/student-edit/{id}")
	public String updateStudent(@PathVariable("id") Long id, Student studentForm) {
		Student student = studentRepository.findById(id).orElse(null);
		if (student == null) {
			return "redirect:/";
		}

		student.setFirstName(studentForm.getFirstName());
		student.setLastName(studentForm.getLastName());
		student.setEmail(studentForm.getEmail());
		student.setMajor(studentForm.getMajor());
		student.setEnrollmentDate(studentForm.getEnrollmentDate());
		student.setGraduationYear(studentForm.getGraduationYear());
		student.setGpa(studentForm.getGpa());
		student.setActive(studentForm.getActive());
		student.setAttendanceRate(studentForm.getAttendanceRate());
		student.setStatus(studentForm.getStatus());

		studentRepository.save(student);
		return "redirect:/student-view/" + id;
	}

	@GetMapping("/student-delete/{id}")
	public String deleteStudent(@PathVariable("id") Long id) {
		Student student = studentRepository.findById(id).orElse(null);
		if (student != null) {
			studentRepository.delete(student);
		}
		return "redirect:/";
	}
}
