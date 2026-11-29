package com.voyara.travel.service;

import com.voyara.travel.dto.AdminForms.BlogForm;
import com.voyara.travel.dto.AdminForms.FaqForm;
import com.voyara.travel.dto.Forms.TestimonialForm;
import com.voyara.travel.entity.BlogPost;
import com.voyara.travel.entity.Booking;
import com.voyara.travel.entity.Faq;
import com.voyara.travel.entity.Testimonial;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.BlogPostRepository;
import com.voyara.travel.repository.FaqRepository;
import com.voyara.travel.repository.NewsletterSubscriberRepository;
import com.voyara.travel.repository.TestimonialRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ContentService {

    private final BlogPostRepository blog;
    private final FaqRepository faqs;
    private final TestimonialRepository testimonials;
    private final NewsletterSubscriberRepository subscribers;

    public ContentService(BlogPostRepository blog,
                          FaqRepository faqs,
                          TestimonialRepository testimonials,
                          NewsletterSubscriberRepository subscribers) {
        this.blog = blog;
        this.faqs = faqs;
        this.testimonials = testimonials;
        this.subscribers = subscribers;
    }

    // ---------- blog ----------

    @Transactional(readOnly = true)
    public Page<BlogPost> published(Pageable pageable) {
        return blog.findByPublishedTrueOrderByPublishedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public List<BlogPost> recent(int limit) {
        return blog.findTop3ByPublishedTrueOrderByPublishedAtDesc();
    }

    @Transactional
    public BlogPost read(String slug) {
        BlogPost post = blog.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> new IllegalArgumentException("Article not found."));
        post.setViews(post.getViews() + 1);
        blog.save(post);
        return post;
    }

    @Transactional(readOnly = true)
    public List<BlogPost> related(Long excludeId) {
        return blog.findTop3ByPublishedTrueAndIdNotOrderByPublishedAtDesc(excludeId);
    }

    @Transactional(readOnly = true)
    public Page<BlogPost> allPosts(Pageable pageable) {
        return blog.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public BlogPost postById(Long id) {
        return blog.findById(id).orElseThrow(() -> new IllegalArgumentException("Article not found."));
    }

    @Transactional
    public void savePost(BlogForm form) {
        BlogPost p = form.getId() == null ? new BlogPost() : postById(form.getId());
        p.setTitle(form.getTitle().trim());
        String slug = form.getSlug() == null || form.getSlug().isBlank()
                ? CatalogService.slugify(form.getTitle())
                : CatalogService.slugify(form.getSlug());
        p.setSlug(slug);
        p.setCategory(form.getCategory() == null ? "" : form.getCategory().trim());
        p.setExcerpt(form.getExcerpt().trim());
        p.setContent(form.getContent());
        p.setCoverImageUrl(form.getCoverImageUrl());
        p.setAuthorName(form.getAuthorName().trim());
        if (form.isPublished() && !p.isPublished()) {
            p.setPublished(true);
            p.setPublishedAt(LocalDate.now());
        } else {
            p.setPublished(form.isPublished());
        }
        blog.save(p);
    }

    @Transactional
    public void togglePost(Long id) {
        BlogPost p = postById(id);
        p.setPublished(!p.isPublished());
        if (p.isPublished() && p.getPublishedAt() == null) {
            p.setPublishedAt(LocalDate.now());
        }
        blog.save(p);
    }

    @Transactional
    public void deletePost(Long id) {
        blog.deleteById(id);
    }

    // ---------- faq ----------

    @Transactional(readOnly = true)
    public List<Faq> activeFaqs() {
        return faqs.findByActiveTrueOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<Faq> allFaqs() {
        return faqs.findAllByOrderBySortOrderAsc();
    }

    @Transactional
    public void saveFaq(FaqForm form) {
        Faq f = form.getId() == null ? new Faq() : faqs.findById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("FAQ not found."));
        f.setQuestion(form.getQuestion().trim());
        f.setAnswer(form.getAnswer());
        f.setSortOrder(form.getSortOrder());
        f.setActive(form.isActive());
        faqs.save(f);
    }

    @Transactional
    public void deleteFaq(Long id) {
        faqs.deleteById(id);
    }

    // ---------- testimonials ----------

    @Transactional(readOnly = true)
    public List<Testimonial> approved() {
        return testimonials.findTop6ByApprovedTrueOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Testimonial> approvedForPackage(Long packageId) {
        return testimonials.approvedForPackage(packageId);
    }

    @Transactional(readOnly = true)
    public Page<Testimonial> all(Pageable pageable) {
        return testimonials.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Testimonial byId(Long id) {
        return testimonials.findById(id).orElseThrow(() -> new IllegalArgumentException("Review not found."));
    }

    @Transactional
    public Testimonial submit(User user, Booking booking, TestimonialForm form) {
        Testimonial t = new Testimonial();
        t.setUser(user);
        t.setBooking(booking);
        t.setAuthorName(user.getFullName());
        t.setAuthorLocation(form.getAuthorLocation());
        t.setRating(form.getRating());
        t.setContent(form.getContent());
        t.setApproved(false);
        return testimonials.save(t);
    }

    @Transactional
    public void setApproved(Long id, boolean approved) {
        Testimonial t = byId(id);
        t.setApproved(approved);
        testimonials.save(t);
    }

    @Transactional
    public void deleteTestimonial(Long id) {
        testimonials.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long pendingTestimonials() {
        return testimonials.countByApprovedFalse();
    }

    // ---------- newsletter ----------

    @Transactional
    public boolean subscribe(String email) {
        String normalized = email.trim().toLowerCase();
        if (subscribers.existsByEmailIgnoreCase(normalized)) {
            return false;
        }
        com.voyara.travel.entity.NewsletterSubscriber s = new com.voyara.travel.entity.NewsletterSubscriber();
        s.setEmail(normalized);
        subscribers.save(s);
        return true;
    }

    @Transactional(readOnly = true)
    public Page<com.voyara.travel.entity.NewsletterSubscriber> subscriberPage(Pageable pageable) {
        return subscribers.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public long subscriberCount() {
        return subscribers.countByActiveTrue();
    }
}
