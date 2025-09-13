import static spark.Spark.*;
import com.google.gson.Gson;
import com.user.management.*;
import java.util.List;

public class SparkApp {
    private static UserDAO userDAO = new UserDAOImpl();
    private static Gson gson = new Gson();
    
    public static void main(String[] args) {
        // Set port
        port(4567);
        
        // Serve static files
        staticFiles.location("/static");
        
        // Routes
        get("/", (req, res) -> {
            List<User> users = userDAO.getAllUsers();
            return buildUserListHTML(users);
        });
        
        get("/users", (req, res) -> {
            res.type("application/json");
            return gson.toJson(userDAO.getAllUsers());
        });
        
        get("/users/new", (req, res) -> {
            return buildNewUserFormHTML();
        });
        
        post("/users", (req, res) -> {
            String name = req.queryParams("name");
            String email = req.queryParams("email");
            String password = req.queryParams("password");
            
            if (name == null || email == null || password == null || 
                name.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
                res.status(400);
                return "All fields are required";
            }
            
            try {
                User user = new User(name.trim(), email.trim(), password.trim());
                userDAO.addUser(user);
                res.redirect("/");
                return null;
            } catch (Exception e) {
                res.status(500);
                return "Error creating user: " + e.getMessage();
            }
        });
        
        get("/users/:id/edit", (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            User user = userDAO.getUser(id);
            if (user == null) {
                res.status(404);
                return "User not found";
            }
            return buildEditUserFormHTML(user);
        });
        
        post("/users/:id", (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            String name = req.queryParams("name");
            String email = req.queryParams("email");
            String password = req.queryParams("password");
            
            if (name == null || email == null || password == null || 
                name.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
                res.status(400);
                return "All fields are required";
            }
            
            try {
                User user = new User(id, name.trim(), email.trim(), password.trim());
                userDAO.updateUser(user);
                res.redirect("/");
                return null;
            } catch (Exception e) {
                res.status(500);
                return "Error updating user: " + e.getMessage();
            }
        });
        
        post("/users/:id/delete", (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            try {
                userDAO.deleteUser(id);
                res.redirect("/");
                return null;
            } catch (Exception e) {
                res.status(500);
                return "Error deleting user: " + e.getMessage();
            }
        });
        
        System.out.println("Server started at http://localhost:4567");
    }
    
    private static String buildUserListHTML(List<User> users) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head>");
        html.append("<title>User Management</title>");
        html.append("<style>body{font-family:Arial,sans-serif;margin:40px;background:#f5f5f5}");
        html.append(".container{max-width:800px;margin:0 auto;background:white;padding:30px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1)}");
        html.append("h1{color:#333;text-align:center;margin-bottom:30px}");
        html.append("table{width:100%;border-collapse:collapse;margin:20px 0}");
        html.append("th,td{padding:12px;text-align:left;border-bottom:1px solid #ddd}");
        html.append("th{background-color:#f8f9fa;font-weight:bold}");
        html.append("tr:hover{background-color:#f5f5f5}");
        html.append(".btn{padding:8px 16px;margin:2px;text-decoration:none;border-radius:4px;font-size:14px}");
        html.append(".btn-primary{background:#007bff;color:white}.btn-primary:hover{background:#0056b3}");
        html.append(".btn-warning{background:#ffc107;color:#212529}.btn-warning:hover{background:#e0a800}");
        html.append(".btn-danger{background:#dc3545;color:white}.btn-danger:hover{background:#c82333}");
        html.append(".add-btn{display:inline-block;margin-bottom:20px}</style>");
        html.append("</head><body>");
        html.append("<div class='container'>");
        html.append("<h1>User Management System</h1>");
        html.append("<a href='/users/new' class='btn btn-primary add-btn'>Add New User</a>");
        
        if (users.isEmpty()) {
            html.append("<p>No users found.</p>");
        } else {
            html.append("<table>");
            html.append("<thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Actions</th></tr></thead>");
            html.append("<tbody>");
            for (User user : users) {
                html.append("<tr>");
                html.append("<td>").append(user.getId()).append("</td>");
                html.append("<td>").append(user.getName()).append("</td>");
                html.append("<td>").append(user.getEmail()).append("</td>");
                html.append("<td>");
                html.append("<a href='/users/").append(user.getId()).append("/edit' class='btn btn-warning'>Edit</a>");
                html.append("<form style='display:inline' method='post' action='/users/").append(user.getId()).append("/delete' onsubmit='return confirm(\"Are you sure?\")'>");
                html.append("<button type='submit' class='btn btn-danger'>Delete</button>");
                html.append("</form>");
                html.append("</td>");
                html.append("</tr>");
            }
            html.append("</tbody></table>");
        }
        
        html.append("</div></body></html>");
        return html.toString();
    }
    
    private static String buildNewUserFormHTML() {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head>");
        html.append("<title>Add New User</title>");
        html.append("<style>body{font-family:Arial,sans-serif;margin:40px;background:#f5f5f5}");
        html.append(".container{max-width:500px;margin:0 auto;background:white;padding:30px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1)}");
        html.append("h1{color:#333;text-align:center;margin-bottom:30px}");
        html.append(".form-group{margin-bottom:20px}");
        html.append("label{display:block;margin-bottom:5px;font-weight:bold;color:#555}");
        html.append("input[type='text'],input[type='email'],input[type='password']{width:100%;padding:10px;border:1px solid #ddd;border-radius:4px;font-size:16px;box-sizing:border-box}");
        html.append("input:focus{outline:none;border-color:#007bff;box-shadow:0 0 0 2px rgba(0,123,255,0.25)}");
        html.append(".btn{padding:12px 24px;margin:10px 5px 0 0;text-decoration:none;border-radius:4px;font-size:16px;border:none;cursor:pointer}");
        html.append(".btn-primary{background:#007bff;color:white}.btn-primary:hover{background:#0056b3}");
        html.append(".btn-secondary{background:#6c757d;color:white}.btn-secondary:hover{background:#545b62}</style>");
        html.append("</head><body>");
        html.append("<div class='container'>");
        html.append("<h1>Add New User</h1>");
        html.append("<form method='post' action='/users'>");
        html.append("<div class='form-group'>");
        html.append("<label for='name'>Name:</label>");
        html.append("<input type='text' id='name' name='name' required>");
        html.append("</div>");
        html.append("<div class='form-group'>");
        html.append("<label for='email'>Email:</label>");
        html.append("<input type='email' id='email' name='email' required>");
        html.append("</div>");
        html.append("<div class='form-group'>");
        html.append("<label for='password'>Password:</label>");
        html.append("<input type='password' id='password' name='password' required>");
        html.append("</div>");
        html.append("<button type='submit' class='btn btn-primary'>Create User</button>");
        html.append("<a href='/' class='btn btn-secondary'>Cancel</a>");
        html.append("</form>");
        html.append("</div></body></html>");
        return html.toString();
    }
    
    private static String buildEditUserFormHTML(User user) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head>");
        html.append("<title>Edit User</title>");
        html.append("<style>body{font-family:Arial,sans-serif;margin:40px;background:#f5f5f5}");
        html.append(".container{max-width:500px;margin:0 auto;background:white;padding:30px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1)}");
        html.append("h1{color:#333;text-align:center;margin-bottom:30px}");
        html.append(".form-group{margin-bottom:20px}");
        html.append("label{display:block;margin-bottom:5px;font-weight:bold;color:#555}");
        html.append("input[type='text'],input[type='email'],input[type='password']{width:100%;padding:10px;border:1px solid #ddd;border-radius:4px;font-size:16px;box-sizing:border-box}");
        html.append("input:focus{outline:none;border-color:#007bff;box-shadow:0 0 0 2px rgba(0,123,255,0.25)}");
        html.append(".btn{padding:12px 24px;margin:10px 5px 0 0;text-decoration:none;border-radius:4px;font-size:16px;border:none;cursor:pointer}");
        html.append(".btn-primary{background:#007bff;color:white}.btn-primary:hover{background:#0056b3}");
        html.append(".btn-secondary{background:#6c757d;color:white}.btn-secondary:hover{background:#545b62}</style>");
        html.append("</head><body>");
        html.append("<div class='container'>");
        html.append("<h1>Edit User</h1>");
        html.append("<form method='post' action='/users/").append(user.getId()).append("'>");
        html.append("<div class='form-group'>");
        html.append("<label for='name'>Name:</label>");
        html.append("<input type='text' id='name' name='name' value='").append(user.getName()).append("' required>");
        html.append("</div>");
        html.append("<div class='form-group'>");
        html.append("<label for='email'>Email:</label>");
        html.append("<input type='email' id='email' name='email' value='").append(user.getEmail()).append("' required>");
        html.append("</div>");
        html.append("<div class='form-group'>");
        html.append("<label for='password'>Password:</label>");
        html.append("<input type='password' id='password' name='password' value='").append(user.getPassword()).append("' required>");
        html.append("</div>");
        html.append("<button type='submit' class='btn btn-primary'>Update User</button>");
        html.append("<a href='/' class='btn btn-secondary'>Cancel</a>");
        html.append("</form>");
        html.append("</div></body></html>");
        return html.toString();
    }
}
