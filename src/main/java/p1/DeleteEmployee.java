package p1;
import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DeleteEmployee")
public class DeleteEmployee extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");
            PreparedStatement ps = con.prepareStatement("DELETE FROM employees WHERE emp_id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            con.close();
            response.sendRedirect("ViewEmployees");
        } catch (Exception e) { response.getWriter().println(e.getMessage()); }
    }
}
