package p1;

import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SaveEmployee")
@MultipartConfig(maxFileSize = 16177215) // Max file size approx 16MB
public class SaveEmployee extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 1. Get Form Data
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String desig = request.getParameter("desig");
        String salaryStr = request.getParameter("salary");
        
        InputStream inputStream = null; 
        Part filePart = request.getPart("photo");
        
        if (filePart != null && filePart.getSize() > 0) {
            inputStream = filePart.getInputStream();
        }

        try {
            // 2. Validate salary is not empty
            double salary = (salaryStr != null && !salaryStr.isEmpty()) ? Double.parseDouble(salaryStr) : 0.0;

            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");

            // 3. SQL with Photo support
            String sql = "INSERT INTO employees (emp_id, name, email, designation, salary, photo) VALUES (emp_seq.NEXTVAL, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, desig);
            ps.setDouble(4, salary);

            if (inputStream != null) {
                ps.setBlob(5, inputStream);
            } else {
                ps.setNull(5, java.sql.Types.BLOB);
            }

            int row = ps.executeUpdate();
            con.close();

            // 4. Redirect back to the responsive dashboard
            if (row > 0) {
                response.sendRedirect("ViewEmployees");
            }
        } catch (Exception e) {
            // PROFESSIONAL ERROR VIEW: Keeps the look consistent even if things go wrong
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            out.println("<html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<style>body{font-family:sans-serif; background:#f8f9fa; display:flex; justify-content:center; align-items:center; height:100vh; padding:20px; text-align:center;} "
                    + ".card{background:white; padding:30px; border-radius:10px; box-shadow:0 4px 10px rgba(0,0,0,0.1); width:100%; max-width:400px;}</style></head><body>");
            out.println("<div class='card'><h3 style='color:#e74c3c;'>Database Error</h3><p>" + e.getMessage() + "</p>");
            out.println("<a href='index.html' style='color:#3498db; text-decoration:none;'>← Try Again</a></div></body></html>");
        }
    }
}
