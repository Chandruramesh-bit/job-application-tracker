public class Application {
    private String company;
    private String role;
    private String status; // Applied, Interview or Rejected

    public Application(String company, String role, String status) {
        this.company = company;
        this.role = role;
        this.status = status;
    }

    public String getCompany() { return company; }
    public String getRole() { return role; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return company + " | " + role + " | " + status;
    }
}
