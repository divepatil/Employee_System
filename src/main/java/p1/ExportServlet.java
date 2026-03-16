package p1;

import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ExportServlet")
public class ExportServlet extends HttpServlet {
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		// 1. Set the response type to CSV so the browser knows it's a file
		response.setContentType("text/csv");
		response.setHeader("Content-Disposition", "attachment; filename=Employee_Records.csv");

		try (PrintWriter writer = response.getWriter()) {
			// 2. Write the Column Headers
			writer.println("ID,Name,Email,Role,Salary");

			// 3. Database Connection (Ensure these match your working ViewEmployees settings)
			Class.forName("oracle.jdbc.driver.OracleDriver");
			Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");
			
			Statement stmt = con.createStatement();
			ResultSet rs = stmt.executeQuery("SELECT * FROM employees ORDER BY emp_id ASC");

			// 4. Write each employee record to the file
			while (rs.next()) {
				writer.println(rs.getInt(1) + "," + 
							   rs.getString(2) + "," + 
							   rs.getString(3) + "," + 
							   rs.getString(4) + "," + 
							   rs.getDouble(5));
			}
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
