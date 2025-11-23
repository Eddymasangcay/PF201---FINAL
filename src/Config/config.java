package Config;

import java.sql.*;

public class config {
    
    public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC");
            String dbPath = new java.io.File("services.db").getAbsolutePath();
            con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            try (Statement s = con.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
            }
            // Connection successful message suppressed to reduce console noise
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e);
        }
        return con;
    }

    public void addRecord(String sql, Object... values) {
        try (Connection conn = config.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                if (values[i] instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) values[i]);
                } else if (values[i] instanceof Double) {
                    pstmt.setDouble(i + 1, (Double) values[i]);
                } else if (values[i] instanceof Float) {
                    pstmt.setFloat(i + 1, (Float) values[i]);
                } else if (values[i] instanceof Long) {
                    pstmt.setLong(i + 1, (Long) values[i]);
                } else if (values[i] instanceof Boolean) {
                    pstmt.setBoolean(i + 1, (Boolean) values[i]);
                } else if (values[i] instanceof java.util.Date) {
                    pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) values[i]).getTime()));
                } else if (values[i] instanceof java.sql.Date) {
                    pstmt.setDate(i + 1, (java.sql.Date) values[i]);
                } else if (values[i] instanceof java.sql.Timestamp) {
                    pstmt.setTimestamp(i + 1, (java.sql.Timestamp) values[i]);
                } else {
                    pstmt.setString(i + 1, values[i].toString());
                }
            }

            pstmt.executeUpdate();
            System.out.println("Record added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
    }

    public int addRecordAndGetId(String sql, Object... values) {
        try (Connection conn = config.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                if (values[i] instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) values[i]);
                } else if (values[i] instanceof Double) {
                    pstmt.setDouble(i + 1, (Double) values[i]);
                } else if (values[i] instanceof Float) {
                    pstmt.setFloat(i + 1, (Float) values[i]);
                } else if (values[i] instanceof Long) {
                    pstmt.setLong(i + 1, (Long) values[i]);
                } else if (values[i] instanceof Boolean) {
                    pstmt.setBoolean(i + 1, (Boolean) values[i]);
                } else if (values[i] instanceof java.util.Date) {
                    pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) values[i]).getTime()));
                } else if (values[i] instanceof java.sql.Date) {
                    pstmt.setDate(i + 1, (java.sql.Date) values[i]);
                } else if (values[i] instanceof java.sql.Timestamp) {
                    pstmt.setTimestamp(i + 1, (java.sql.Timestamp) values[i]);
                } else {
                    pstmt.setString(i + 1, values[i].toString());
                }
            }

            pstmt.executeUpdate();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
        return -1;
    }

    public void viewRecords(String sqlQuery, String[] columnHeaders, String[] columnNames) {
        if (columnHeaders.length != columnNames.length) {
            System.out.println("Error: Mismatch between column headers and column names.");
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                throw new SQLException("Database connection is null");
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                 ResultSet rs = pstmt.executeQuery()) {

                StringBuilder headerLine = new StringBuilder();
                headerLine.append("--------------------------------------------------------------------------------\n| ");
                for (String header : columnHeaders) {
                    headerLine.append(String.format("%-20s | ", header));
                }
                headerLine.append("\n--------------------------------------------------------------------------------");

                System.out.println(headerLine.toString());

                while (rs.next()) {
                    StringBuilder row = new StringBuilder("| ");
                    for (String colName : columnNames) {
                        String value = rs.getString(colName);
                        row.append(String.format("%-20s | ", value != null ? value : ""));
                    }
                    System.out.println(row.toString());
                }
                System.out.println("--------------------------------------------------------------------------------");

            }
        } catch (SQLException e) {
            System.out.println("Error retrieving records: " + e.getMessage());
        }
    }

    public java.util.List<java.util.Map<String, Object>> fetchRecords(String sqlQuery, Object... values) {
        java.util.List<java.util.Map<String, Object>> records = new java.util.ArrayList<>();

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                throw new SQLException("Database connection is null");
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
                for (int i = 0; i < values.length; i++) {
                    pstmt.setObject(i + 1, values[i]);
                }

                ResultSet rs = pstmt.executeQuery();
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    java.util.Map<String, Object> row = new java.util.HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metaData.getColumnName(i), rs.getObject(i));
                    }
                    records.add(row);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching records: " + e.getMessage());
        }

        return records;
    }

    public int updateRecord(String sql, Object... params) {
        int affected = 0;
        try (java.sql.Connection conn = connectDB();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            affected = pstmt.executeUpdate();
        } catch (Exception e) {
            println("DB Error: " + e.getMessage());
        }
        return affected;
    }

    public void viewRecords(String sql, String[] headers, String[] cols, Object... params) {
        java.util.List<java.util.Map<String, Object>> rows = fetchRecords(sql, params);
        println("------------------------------------------------------------------------------------------");
        for (String h : headers) {
            System.out.printf("| %-15s ", h);
        }
        println("|");
        println("------------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> r : rows) {
            for (String c : cols) {
                System.out.printf("| %-15s ", r.get(c));
            }
            println("|");
        }
        println("------------------------------------------------------------------------------------------");
    }

    public void print(String s) {
        System.out.print(s);
    }

    public void println(String s) {
        System.out.println(s);
    }

    public void printf(String format, Object... args) {
        System.out.printf(format, args);
    }

    public static void initializeSchema() {
        try (Connection conn = config.connectDB();
             Statement stmt = conn.createStatement()) {
            String createUsers = "CREATE TABLE IF NOT EXISTS tbl_user (\n" +
                    " u_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " u_name TEXT NOT NULL,\n" +
                    " u_email TEXT NOT NULL UNIQUE,\n" +
                    " u_type TEXT NOT NULL,\n" +
                    " u_status TEXT NOT NULL DEFAULT 'Pending' CHECK (u_status IN ('Pending','Approved')),\n" +
                    " u_pass TEXT NOT NULL\n" +
                    ")";
            String createTransportation = "CREATE TABLE IF NOT EXISTS tbl_transportation (\n" +
                    " t_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " t_name TEXT NOT NULL,\n" +
                    " t_desc TEXT,\n" +
                    " capacity INTEGER,\n" +
                    " price REAL,\n" +
                    " staff_owner_id INTEGER,\n" +
                    " schedule_date TEXT,\n" +
                    " t_status TEXT NOT NULL DEFAULT 'Scheduled' CHECK (t_status IN ('Scheduled','Completed','Expired')),\n" +
                    " archived INTEGER NOT NULL DEFAULT 0\n" +
                    ")";
                String createBookings = "CREATE TABLE IF NOT EXISTS tbl_booking (\n" +
                    " b_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " u_id INTEGER NOT NULL,\n" +
                    " t_id INTEGER NOT NULL,\n" +
                    " booking_date TEXT NOT NULL,\n" +
                    " status TEXT NOT NULL,\n" +
                    " payment_status TEXT NOT NULL DEFAULT 'Pending' CHECK (payment_status IN ('Pending','Paid','Refunded')) ,\n" +
                    " FOREIGN KEY (u_id) REFERENCES tbl_user(u_id),\n" +
                    " FOREIGN KEY (t_id) REFERENCES tbl_transportation(t_id)\n" +
                    ")";
                String createReceipts = "CREATE TABLE IF NOT EXISTS tbl_receipt (\n" +
                    " r_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " b_id INTEGER NOT NULL,\n" +
                    " u_id INTEGER,\n" +
                    " u_name TEXT,\n" +
                    " t_id INTEGER,\n" +
                    " t_name TEXT,\n" +
                    " price REAL,\n" +
                    " booking_date TEXT,\n" +
                    " FOREIGN KEY (b_id) REFERENCES tbl_booking(b_id),\n" +
                    " FOREIGN KEY (u_id) REFERENCES tbl_user(u_id),\n" +
                    " FOREIGN KEY (t_id) REFERENCES tbl_transportation(t_id)\n" +
                    ")";
            stmt.executeUpdate(createUsers);
            stmt.executeUpdate("UPDATE tbl_user SET u_status = 'Pending' WHERE u_status IS NULL");
            stmt.executeUpdate(createTransportation);
            try { stmt.executeUpdate("ALTER TABLE tbl_transportation ADD COLUMN schedule_date TEXT"); } catch (Exception ignore) {}
            try { stmt.executeUpdate("ALTER TABLE tbl_transportation ADD COLUMN t_status TEXT NOT NULL DEFAULT 'Scheduled'"); } catch (Exception ignore) {}
            try { stmt.executeUpdate("ALTER TABLE tbl_transportation ADD COLUMN archived INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignore) {}
            stmt.executeUpdate(createBookings);
            try {
                java.sql.ResultSet fkRs = stmt.executeQuery("PRAGMA foreign_key_list(tbl_booking)");
                boolean hasTRef = false;
                while (fkRs.next()) {
                    String refTable = fkRs.getString("table");
                    String fromCol = fkRs.getString("from");
                    if ("tbl_transportation".equals(refTable) && "t_id".equals(fromCol)) {
                        hasTRef = true;
                        break;
                    }
                }
                fkRs.close();
                if (!hasTRef) {
                    // Non-destructive behavior: do NOT modify the user's database automatically.
                    // Just inform on startup so the operator can run a migration manually if desired.
                    new config().println("Warning: tbl_booking missing foreign key on t_id. No automatic migration performed.");
                }
            } catch (Exception e) {
                new config().println("Could not verify tbl_booking foreign keys: " + e.getMessage());
            }
            stmt.executeUpdate(createReceipts);
            try { stmt.executeUpdate("ALTER TABLE tbl_booking ADD COLUMN payment_status TEXT NOT NULL DEFAULT 'Pending'"); } catch (Exception ignore) {}
            try {
                java.sql.ResultSet rs = stmt.executeQuery("PRAGMA table_info(tbl_booking)");
                boolean hasClientId = false;
                boolean hasUId = false;
                boolean hasUserId = false;
                while (rs.next()) {
                    String colName = rs.getString("name");
                    if ("client_id".equals(colName)) hasClientId = true;
                    if ("u_id".equals(colName)) hasUId = true;
                    if ("user_id".equals(colName)) hasUserId = true;
                }
                rs.close();
                if (hasClientId && !hasUId) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_booking RENAME COLUMN client_id TO u_id"); } catch (Exception ignore) {}
                }
                if (hasUserId && !hasUId) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_booking RENAME COLUMN user_id TO u_id"); } catch (Exception ignore) {}
                }
            } catch (Exception ignore) {}
            try {
                java.sql.ResultSet rs = stmt.executeQuery("PRAGMA table_info(tbl_receipt)");
                java.util.Set<String> cols = new java.util.HashSet<>();
                while (rs.next()) {
                    cols.add(rs.getString("name"));
                }
                rs.close();
                if (!cols.contains("u_id")) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_receipt ADD COLUMN u_id INTEGER"); } catch (Exception ignore) {}
                }
                if (!cols.contains("u_name")) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_receipt ADD COLUMN u_name TEXT"); } catch (Exception ignore) {}
                }
                if (!cols.contains("t_id")) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_receipt ADD COLUMN t_id INTEGER"); } catch (Exception ignore) {}
                }
                if (!cols.contains("t_name")) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_receipt ADD COLUMN t_name TEXT"); } catch (Exception ignore) {}
                }
                if (!cols.contains("price")) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_receipt ADD COLUMN price REAL"); } catch (Exception ignore) {}
                }
                if (!cols.contains("booking_date")) {
                    try { stmt.executeUpdate("ALTER TABLE tbl_receipt ADD COLUMN booking_date TEXT"); } catch (Exception ignore) {}
                }
            } catch (Exception ignore) {}
        } catch (Exception e) {
            new config().println("Schema init failed: " + e.getMessage());
        }
    }
}
