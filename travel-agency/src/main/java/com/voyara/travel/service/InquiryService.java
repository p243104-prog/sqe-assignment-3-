package com.voyara.travel.service;

import com.voyara.travel.dto.Forms.InquiryForm;
import com.voyara.travel.entity.Inquiry;
import com.voyara.travel.entity.InquiryStatus;
import com.voyara.travel.entity.InquiryType;
import com.voyara.travel.repository.InquiryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InquiryService {

    private final InquiryRepository inquiries;

    public InquiryService(InquiryRepository inquiries) {
        this.inquiries = inquiries;
    }

    @Transactional
    public Inquiry create(InquiryForm form, InquiryType type) {
        Inquiry i = new Inquiry();
        i.setType(type);
        i.setName(form.getName().trim());
        i.setEmail(form.getEmail().trim());
        i.setPhone(form.getPhone());
        i.setSubject(form.getSubject());
        i.setMessage(form.getMessage());
        if (type == InquiryType.CUSTOM_TRIP) {
            i.setTravelDate(form.getTravelDate());
            i.setBudgetRange(form.getBudgetRange());
            i.setPartySize(form.getPartySize());
            i.setDestinationInterest(form.getDestinationInterest());
        }
        return inquiries.save(i);
    }

    @Transactional(readOnly = true)
    public Page<Inquiry> list(InquiryType type, InquiryStatus status, Pageable pageable) {
        if (type != null) {
            return inquiries.findByTypeOrderByCreatedAtDesc(type, pageable);
        }
        if (status != null) {
            return inquiries.findByStatusOrderByCreatedAtDesc(status, pageable);
        }
        return inquiries.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public void update(Long id, InquiryStatus status, String notes) {
        Inquiry i = inquiries.findById(id).orElseThrow(() -> new IllegalArgumentException("Inquiry not found."));
        i.setStatus(status);
        i.setAdminNotes(notes);
        inquiries.save(i);
    }

    @Transactional(readOnly = true)
    public Inquiry byId(Long id) {
        return inquiries.findById(id).orElseThrow(() -> new IllegalArgumentException("Inquiry not found."));
    }

    @Transactional(readOnly = true)
    public long countNew() {
        return inquiries.countByStatus(InquiryStatus.NEW);
    }
}
