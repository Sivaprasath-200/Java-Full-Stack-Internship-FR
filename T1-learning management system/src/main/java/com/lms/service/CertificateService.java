package com.lms.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.lms.model.Certificate;
import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.User;
import com.lms.repository.CertificateRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.util.FileUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizService quizService;

    @Value("${app.certificate.path:certificates}")
    private String certificatePath;

    @Value("${app.certificate.prefix:CERT-}")
    private String certificatePrefix;

    @Transactional
    public Certificate generateCertificateIfEligible(User student, Course course) throws Exception {
        Optional<Certificate> existing = certificateRepository.findByUserIdAndCourseId(student.getId(), course.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(student.getId(), course.getId())
                .orElseThrow(() -> new IllegalStateException("Student is not enrolled in this course."));

        if (enrollment.getProgress() < 100.0) {
            throw new IllegalStateException("Complete all lessons before generating a certificate.");
        }

        if (!quizService.hasUserPassedCourseQuiz(student.getId(), course.getId())) {
            throw new IllegalStateException("Pass the course quiz before generating a certificate.");
        }

        FileUtils.ensureDirectoryExists(certificatePath);
        String code = certificatePrefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String fileName = code + ".pdf";
        Path pdfPath = Paths.get(certificatePath).toAbsolutePath().normalize().resolve(fileName);

        createPdfCertificate(pdfPath.toString(), student.getName(), course.getTitle(),
                course.getInstructor().getName(), code);

        Certificate certificate = Certificate.builder()
                .user(student)
                .course(course)
                .certificateCode(code)
                .certificateUrl("/certificates/" + fileName)
                .build();

        return certificateRepository.save(certificate);
    }

    private void createPdfCertificate(String filePath, String studentName, String courseTitle,
                                      String instructorName, String certCode) throws Exception {
        Document document = new Document(PageSize.A4.rotate(), 50, 50, 50, 50);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        Font brandFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, new BaseColor(13, 110, 253));
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 32, Font.BOLD, BaseColor.DARK_GRAY);
        Font subtitleFont = new Font(Font.FontFamily.HELVETICA, 14, Font.NORMAL, BaseColor.GRAY);
        Font nameFont = new Font(Font.FontFamily.HELVETICA, 26, Font.BOLD, new BaseColor(33, 37, 41));
        Font courseFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, new BaseColor(25, 135, 84));
        Font metaFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.GRAY);

        Paragraph brand = new Paragraph("LEARNHUB — DATA ALCOTT SYSTEMS", brandFont);
        brand.setAlignment(Element.ALIGN_CENTER);
        brand.setSpacingAfter(20);
        document.add(brand);

        Paragraph title = new Paragraph("CERTIFICATE OF COMPLETION", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(15);
        document.add(title);

        Paragraph presented = new Paragraph("This is to certify that", subtitleFont);
        presented.setAlignment(Element.ALIGN_CENTER);
        presented.setSpacingAfter(10);
        document.add(presented);

        Paragraph student = new Paragraph(studentName, nameFont);
        student.setAlignment(Element.ALIGN_CENTER);
        student.setSpacingAfter(15);
        document.add(student);

        Paragraph completedText = new Paragraph("has successfully completed the course", subtitleFont);
        completedText.setAlignment(Element.ALIGN_CENTER);
        completedText.setSpacingAfter(10);
        document.add(completedText);

        Paragraph course = new Paragraph(courseTitle, courseFont);
        course.setAlignment(Element.ALIGN_CENTER);
        course.setSpacingAfter(30);
        document.add(course);

        String dateStr = java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
        Paragraph footer = new Paragraph(
                "Instructor: " + instructorName + "   |   Issued: " + dateStr + "   |   Certificate ID: " + certCode,
                metaFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    public List<Certificate> findByUser(Long userId) {
        return certificateRepository.findByUserIdOrderByIssuedAtDesc(userId);
    }

    public Certificate getByIdOrThrow(Long id) {
        return certificateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found: " + id));
    }
}
