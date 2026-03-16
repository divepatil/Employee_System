package p1;
import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EditEmployee")
public class EditEmployee extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String id = request.getParameter("id");
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");
            
            PreparedStatement ps = con.prepareStatement("SELECT * FROM employees WHERE emp_id = ?");
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<html><head><style>body{font-family:sans-serif; background:#f4f7f6; padding:50px;} .card{background:white; padding:30px; border-radius:10px; width:350px; margin:auto; box-shadow:0 4px 10px rgba(0,0,0,0.1);} input{width:100%; padding:10px; margin:10px 0; border:1px solid #ddd; border-radius:4px; box-sizing:border-box;} button{width:100%; padding:12px; background:#3498db; color:white; border:none; border-radius:5px; cursor:pointer; font-weight:bold;}</style></head><body>");
                out.println("<div class='card'><h2>Edit Employee</h2>");
                
                // --- 1. MUST ADD enctype="multipart/form-data" ---
                out.println("<form action='UpdateEmployee' method='post' enctype='multipart/form-data'>");
                out.println("<input type='hidden' name='id' value='"+rs.getInt(1)+"'>");
                
                // --- 2. SHOW CURRENT PHOTO ---
                out.println("<div style='text-align:center;'><img src='GetPhotoServlet?id=" + id + "' width='80' height='80' style='border-radius:50%; border:2px solid #ddd;' onerror=\"this.src='https://placeholder.com'\"></div>");
                
                out.println("Name: <input type='text' name='name' value='"+rs.getString(2)+"'>");
                out.println("Email: <input type='email' name='email' value='"+rs.getString(3)+"'>");
                out.println("Role: <input type='text' name='desig' value='"+rs.getString(4)+"'>");
                out.println("Salary: <input type='number' name='salary' value='"+rs.getDouble(5)+"'>");
                
                // --- 3. ADD FILE UPLOAD FIELD ---
                out.println("Change Photo: <input type='file' name='photo' accept='image/*'>");
                
                out.println("<button type='submit'>Update Employee</button>");
                out.println("</form></div></body></html>");
            }
            con.close();
        } catch (Exception e) { out.println(e.getMessage()); }
    }
}
