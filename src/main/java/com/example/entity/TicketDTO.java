package com.example.entity;

public class TicketDTO {

    private Long id;
    private String subject;
    private String description;
    private String status;
    private String customerName;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	@Override
	public String toString() {
		return "TicketDTO [id=" + id + ", subject=" + subject + ", description=" + description + ", status=" + status
				+ ", customerName=" + customerName + "]";
	}
	public TicketDTO(Long id, String subject, String description, String status, String customerName) {
		super();
		this.id = id;
		this.subject = subject;
		this.description = description;
		this.status = status;
		this.customerName = customerName;
	}
	public TicketDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

    // getters & setters
    
    
}

