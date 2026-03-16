package p1;
import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UpdateEmployee")
// --- 1. MUST ADD @MultipartConfig ---
@MultipartConfig(maxFileSize = 16177215)
public class UpdateEmployee extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String desig = request.getParameter("desig");
        double salary = Double.parseDouble(request.getParameter("salary"));

        // --- 2. CATCH THE NEW PHOTO ---
        InputStream inputStream = null;
        Part filePart = request.getPart("photo");
        
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");

            String sql;
            PreparedStatement ps;

            // --- 3. CHECK IF NEW PHOTO WAS UPLOADED ---
            if (filePart != null && filePart.getSize() > 0) {
                inputStream = filePart.getInputStream();
                sql = "UPDATE employees SET name=?, email=?, designation=?, salary=?, photo=? WHERE emp_id=?";
                ps = con.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, desig);
                ps.setDouble(4, salary);
                ps.setBlob(5, inputStream); // Update with new photo
                ps.setInt(6, id);
            } else {
                // Keep the old photo (Don't update the photo column)
                sql = "UPDATE employees SET name=?, email=?, designation=?, salary=? WHERE emp_id=?";
                ps = con.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, desig);
                ps.setDouble(4, salary);
                ps.setInt(5, id);
            }

            ps.executeUpdate();
            con.close();
            response.sendRedirect("ViewEmployees");
        } catch (Exception e) { response.getWriter().println(e.getMessage()); }
    }
}
