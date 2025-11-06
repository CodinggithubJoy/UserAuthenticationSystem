import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServ extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");


        String sql = "SELECT * FROM signup WHERE username = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");

                    if (storedPassword != null && storedPassword.equals(password)) {

                        HttpSession session = req.getSession();
                        session.setAttribute("username", username);

                        // Redirect to dashboard
                        resp.sendRedirect("dashboard.jsp");
                    } else {

                        req.setAttribute("error", "Invalid password!");
                        req.getRequestDispatcher("login.jsp").forward(req, resp);

                    }
                } else {
                    req.setAttribute("error", "Username not found!");
                    req.getRequestDispatcher("login.jsp").forward(req, resp);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("login.jsp").forward(req, resp);
        }
    }
}
