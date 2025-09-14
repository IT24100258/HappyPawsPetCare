package Model.AppointmentManagement;

import java.time.LocalDateTime;

public class Appointment {
    private Integer appointmentId;
    private String petUid;
    private Integer ownerId;
    private Integer staffId;
    private String type;
    private LocalDateTime scheduledAt;
    private String status;
    private LocalDateTime createdAt;
    private String phoneNo;

    public Appointment(Integer appointmentId, String petUid, Integer ownerId, Integer staffId, String type, LocalDateTime scheduledAt, String status, LocalDateTime createdAt, String phoneNo) {
        this.appointmentId = appointmentId;
        this.petUid = petUid;
        this.ownerId = ownerId;
        this.staffId = staffId;
        this.type = type;
        this.scheduledAt = scheduledAt;
        this.status = status;
        this.createdAt = createdAt;
        this.phoneNo = phoneNo;
    }

    public Appointment() {
    }

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getPetUid() {
        return petUid;
    }

    public void setPetUid(String petUid) {
        this.petUid = petUid;
    }

    public Integer getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Integer ownerId) {
        this.ownerId = ownerId;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }
}
