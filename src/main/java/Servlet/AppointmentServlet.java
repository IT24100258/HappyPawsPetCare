package Servlet;

import DAO.AppointmentDAO;
import Model.AppointmentManagement.Appointment;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

import javax.servlet.RequestDispatcher;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@WebServlet("/appointments")
public class AppointmentServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json; charset=UTF-8");
        try {
            String idParam = req.getParameter("id");
            String petUidParam = req.getParameter("petUid");
            String typeParam = req.getParameter("type");
            String statusParam = req.getParameter("status");

            if (idParam != null) {
                int id = Integer.parseInt(idParam);
                Appointment appt = AppointmentDAO.findById(id);
                if (appt == null) {
                    res.setStatus(404);
                    mapper.writeValue(res.getOutputStream(), Collections.singletonMap("error", "Model.AppointmentManagement.Appointment not found"));
                    return;
                }
                mapper.writeValue(res.getOutputStream(), appt);
            } else if ((petUidParam != null && !petUidParam.isBlank()) ||
                    (typeParam != null && !typeParam.isBlank()) ||
                    (statusParam != null && !statusParam.isBlank())) {
                List<Appointment> list = AppointmentDAO.search(petUidParam, typeParam, statusParam);
                mapper.writeValue(res.getOutputStream(), list);
            } else {
                List<Appointment> list = AppointmentDAO.getAll();
                mapper.writeValue(res.getOutputStream(), list);
            }
        } catch (Exception e) {
            res.setStatus(500);
            mapper.writeValue(res.getOutputStream(), Collections.singletonMap("error", e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            String ct = req.getContentType();
            boolean isJson = ct != null && ct.toLowerCase().startsWith("application/json");

            Appointment appt;

            if (isJson) {
                appt = mapper.readValue(req.getInputStream(), Appointment.class);
                AppointmentDAO.insert(appt);
                res.setContentType("application/json; charset=UTF-8");
                mapper.writeValue(res.getOutputStream(), Collections.singletonMap("status", "Model.AppointmentManagement.Appointment created"));
            } else {
                String petUid = req.getParameter("petUid");
                String ownerId = req.getParameter("ownerId");
                String staffId = req.getParameter("staffId");
                String type = req.getParameter("type");
                String date = req.getParameter("date");
                String time = req.getParameter("time");
                String status = req.getParameter("status");

                if (petUid == null || petUid.isBlank() ||
                        ownerId == null || ownerId.isBlank() ||
                        staffId == null || staffId.isBlank() ||
                        type == null || type.isBlank() ||
                        date == null || date.isBlank() ||
                        time == null || time.isBlank() ||
                        status == null || status.isBlank()) {

                    req.setAttribute("error", "All fields are required.");
                    RequestDispatcher rd = req.getRequestDispatcher("views/add-appointment.jsp");
                    try { rd.forward(req, res); } catch (Exception ignored) {}
                    return;
                }

                LocalDateTime when = LocalDateTime.parse(date + "T" + time);

                appt = new Appointment();
                appt.setPetUid(petUid.trim());
                appt.setOwnerId(Integer.valueOf(ownerId));
                appt.setStaffId(Integer.valueOf(staffId));
                appt.setType(type.trim());
                appt.setScheduledAt(when);
                appt.setStatus(status.trim());

                AppointmentDAO.insert(appt);

                res.sendRedirect(req.getContextPath() + "/");
            }
        } catch (Exception e) {
            String ct = req.getContentType();
            boolean isJson = ct != null && ct.toLowerCase().startsWith("application/json");
            if (isJson) {
                res.setStatus(500);
                mapper.writeValue(res.getOutputStream(), Collections.singletonMap("error", e.getMessage()));
            } else {
                req.setAttribute("error", "Failed to create appointment: " + e.getMessage());
                try {
                    RequestDispatcher rd = req.getRequestDispatcher("/add-appointment.jsp");
                    rd.forward(req, res);
                } catch (Exception ignored) {}
            }
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Appointment appt = mapper.readValue(req.getInputStream(), Appointment.class);
            AppointmentDAO.update(appt);
            mapper.writeValue(res.getOutputStream(),
                    Collections.singletonMap("status", "Model.AppointmentManagement.Appointment updated"));
            res.sendRedirect(req.getContextPath() + "/");
        } catch (Exception e) {
            res.setStatus(500);
            mapper.writeValue(res.getOutputStream(), Collections.singletonMap("error", e.getMessage()));
        }

    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            AppointmentDAO.delete(id);
            mapper.writeValue(res.getOutputStream(),
                    Collections.singletonMap("status", "Model.AppointmentManagement.Appointment deleted"));
        } catch (Exception e) {
            res.setStatus(500);
            mapper.writeValue(res.getOutputStream(), Collections.singletonMap("error", e.getMessage()));
        }
    }
}
