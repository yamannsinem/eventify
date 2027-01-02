package com.eventify.user;

import com.eventify.event.Provinces;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganizerApplicationService {

    private final OrganizerApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final UserSessions userSessions;
    private final Clock clock;

    public OrganizerApplicationService(OrganizerApplicationRepository applicationRepository,
                                       UserRepository userRepository, UserSessions userSessions, Clock clock) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.userSessions = userSessions;
        this.clock = clock;
    }

    @Transactional
    public OrganizerApplication apply(String email, OrganizerApplicationForm form) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        if (user.getRole() != Role.USER) {
            throw new ApplicationException("Organizatör başvurusunu yalnızca müşteri hesapları yapabilir.");
        }
        if (applicationRepository.existsByUserIdAndStatus(user.getId(), ApplicationStatus.PENDING)) {
            throw new ApplicationException("Değerlendirmede olan bir başvurun zaten var.");
        }
        if (!Provinces.contains(form.getCity())) {
            throw new ApplicationException("Listeden bir il seç.");
        }
        String website = form.getWebsite() == null || form.getWebsite().isBlank() ? null : form.getWebsite().trim();
        return applicationRepository.save(new OrganizerApplication(user, form.getOrganizationName().trim(),
                form.getPhone().trim(), form.getCity().trim(), website, form.getDescription().trim(),
                LocalDateTime.now(clock)));
    }

    @Transactional(readOnly = true)
    public OrganizerApplicationForm newForm(String email) {
        OrganizerApplicationForm form = new OrganizerApplicationForm();
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> form.setPhone(user.getPhone()));
        return form;
    }

    @Transactional(readOnly = true)
    public List<OrganizerApplication> findForUser(String email) {
        return applicationRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public List<OrganizerApplication> findAll() {
        return applicationRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long countPending() {
        return applicationRepository.countByStatus(ApplicationStatus.PENDING);
    }

    @Transactional
    public OrganizerApplication approve(Long id) {
        OrganizerApplication application = findPending(id);
        User user = application.getUser();
        user.setRole(Role.ORGANIZER);
        userRepository.save(user);
        application.approve(LocalDateTime.now(clock));
        userSessions.end(user.getEmail());
        return applicationRepository.save(application);
    }

    @Transactional
    public OrganizerApplication reject(Long id, String note) {
        if (note == null || note.trim().length() < 10) {
            throw new ApplicationException("Ret gerekçesi en az 10 karakter olmalı.");
        }
        OrganizerApplication application = findPending(id);
        application.reject(note.trim(), LocalDateTime.now(clock));
        return applicationRepository.save(application);
    }

    private OrganizerApplication findPending(Long id) {
        OrganizerApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Başvuru bulunamadı."));
        if (!application.isPending()) {
            throw new ApplicationException("Bu başvuru zaten sonuçlandırılmış.");
        }
        return application;
    }
}
