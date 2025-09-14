package Servlet;

import DAO.StaffDAO;
import DAO.OwnerDAO;
import Model.AppointmentManagement.Owner;
import Model.AppointmentManagement.Staff;
import Util.PasswordUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // Simple allow-lists to keep "next" sane
    private static final Set<String> STAFF_ONLY_PREFIXES = Set.of(
            "/views/receptionist-dashboard.jsp",
            "/views/staff-home.jsp",
            "/views/staff" // any subpages under /views/staff...
    );
    private static final Set<String> OWNER_DEFAULT_PAGES = Set.of(
            "/views/user_appointments.jsp",
            "/views/user-appointments.jsp", // in case you used a hyphen elsewhere
            "/index.jsp",
            "/" // home
    );

    private static boolean isAbsoluteOrExternal(String path) {
        if (path == null) return false;
        String p = path.trim();
        // disallow external redirects
        return p.startsWith("http://") || p.startsWith("https://");
    }

    private static String sanitizeNext(String next) {
        if (next == null) return null;
        next = next.trim();
        // must be an app-internal absolute path
        if (next.isEmpty() || isAbsoluteOrExternal(next) || !next.startsWith("/")) return null;
        // prevent CRLF etc.
        if (next.contains("\r") || next.contains("\n")) return null;
        return next;
    }

    private static boolean startsWithAny(String value, Set<String> prefixes) {
        if (value == null) return false;
        for (String p : prefixes) {
            if (value.equals(p) || value.startsWith(p)) return true;
        }
        return false;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String rawNext = req.getParameter("next");
        String next = sanitizeNext(rawNext);

        if (email == null || password == null || email.isBlank() || password.isBlank()) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?e=Email+and+password+required");
            return;
        }

        try {
            // --- STAFF FIRST ---
            Staff staff = StaffDAO.findByEmail(email);
            if (staff != null && PasswordUtil.verify(password, staff.getPasswordHash())) {
                HttpSession session = req.getSession(true);
                session.setAttribute("authType", "staff");
                session.setAttribute("staffId", staff.getStaffId());
                session.setAttribute("staffName", staff.getFullName());
                session.setAttribute("staffRole", staff.getRole());
                session.setAttribute("email", staff.getEmail());

                String role = staff.getRole() == null ? "" : staff.getRole().trim().toLowerCase();

                // role-based defaults
                String defaultStaffHome = "/views/staff-home.jsp";
                if ("receptionist".equals(role)) {
                    defaultStaffHome = "/views/receptionist-dashboard.jsp";
                }

                // For staff, allow any internal 'next' (including staff pages).
                String dest = (next != null) ? next : defaultStaffHome;
                res.sendRedirect(req.getContextPath() + dest);
                return;
            }

            // --- THEN OWNER ---
            Owner owner = OwnerDAO.findByEmail(email);
            if (owner != null && PasswordUtil.verify(password, owner.getPasswordHash())) {
                HttpSession session = req.getSession(true);
                session.setAttribute("authType", "owner");
                session.setAttribute("ownerId", owner.getOwnerId());
                session.setAttribute("ownerName", owner.getFullName());
                session.setAttribute("email", owner.getEmail());

                // Default owner landing
                String defaultOwnerHome = "/views/user_appointments.jsp";

                // If 'next' points to a staff-only page, ignore it.
                String dest;
                if (next != null && !startsWithAny(next, STAFF_ONLY_PREFIXES)) {
                    // Optional: if you want to restrict owners to known owner-safe pages, you could also
                    // require next to be in OWNER_DEFAULT_PAGES or under a "/views/user" prefix.
                    dest = next;
                } else {
                    dest = defaultOwnerHome;
                }

                res.sendRedirect(req.getContextPath() + dest);
                return;
            }

            // No match
            res.sendRedirect(req.getContextPath() + "/login.jsp?e=Invalid+credentials");
        } catch (Exception e) {
            e.printStackTrace();
            res.sendRedirect(req.getContextPath() + "/login.jsp?e=Server+error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/login.jsp");
    }
}
