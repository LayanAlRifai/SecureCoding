package shiptrack;

public abstract class User {
    private String userId;
    private String username;
    protected String passwordHash;
    protected String salt;
    private String role;
    private String contactNumber;
    private String idNumber;

    protected int loginAttempts = 0;
    protected boolean isLocked = false;


//    Sets up a new user account when created
    public User(String userId, String username, String password, String role, String contactNumber, String idNumber) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.contactNumber = contactNumber;
        this.idNumber = idNumber;

        this.salt = Security.generateSalt(); //Creates random "salt"
        this.passwordHash = Security.hashPassword(password, this.salt); //hashes the password using the salt
    }

//    Checks if someone can log in
    public boolean login(String username, String providedPassword) {

        //check username
        if (!this.username.equals(username)) {
            return false;
        }

        //check if the account is locked
        if (this.isLocked) {
            System.out.println("Account is Locked! Please contact administrator.");
            return false;
        }

        //hash the typed password with salt
        String providedHash = Security.hashPassword(providedPassword, this.salt);

        //compare the new calculated salted-hash with the stored one
        if (this.passwordHash.equals(providedHash)) {
            this.loginAttempts = 0;  //if login is success it will reset the failed login attempts to 0
            MyLogger.writeToLog(username + " logged in successfully.");
            return true;
        } else {
            this.loginAttempts++;
            int maxAttempts = Security.getMaxLoginAttempts();

            if (this.loginAttempts >= maxAttempts) {
                this.isLocked = true;
                System.out.println("!!! Account Locked due to " + maxAttempts + " failed login attempts !!!");
                MyLogger.writeToLog("Account " + username + " has been locked due to too many failed login attempts.");
                DataStore.saveUsers();  // Save locked status immediately

            }

            return false;
        }
    }

    // Add this method to User class
    public boolean changePassword(String oldPassword, String newPassword) {
        // Verify old password
        String oldHash = Security.hashPassword(oldPassword, this.salt);
        if (!this.passwordHash.equals(oldHash)) {
            System.out.println("Current password is incorrect!");
            return false;
        }

        // Check if new password is strong enough
        if (!Security.isPasswordStrong(newPassword)) {
            System.out.println("New password is not strong enough! " + Security.getPolicyDescription());
            return false;
        }

        // Check if new password is different from old password
        if (oldPassword.equals(newPassword)) {
            System.out.println("New password must be different from current password!");
            return false;
        }

        // Update password
        this.salt = Security.generateSalt();
        this.passwordHash = Security.hashPassword(newPassword, this.salt);
        MyLogger.writeToLog("User " + username + " changed password.");
        return true;
    }



    // Getters and Setters
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getUserId() { return userId; }
    public String getContactNumber() { return contactNumber; }
    public String getIdNumber() { return idNumber; }

    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { this.isLocked = locked; }
    public int getLoginAttempts() { return loginAttempts; }
    public void setLoginAttempts(int attempts) { this.loginAttempts = attempts; }

    public String getProfileInfo() {
        return "Username: " + username + " | Role: " + role + " | ID Number: " + idNumber + " | Contact: " + contactNumber;
    }

    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }

    public void setSecurityData(String hash, String salt) {
        this.passwordHash = hash;
        this.salt = salt;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public void unlock() {
        this.isLocked = false;
        this.loginAttempts = 0;
        System.out.println("Account has been unlocked.");
        MyLogger.writeToLog("Account " + username + " has been unlocked.");
        DataStore.saveUsers();  // Save unlocked status
    }

    // Add these methods to User class for saving/loading lock status
    public boolean getIsLocked() {
        return isLocked;
    }


    // Add this method to set both lock status and attempts
    public void setLockStatus(boolean locked) {
        this.isLocked = locked;
    }
}