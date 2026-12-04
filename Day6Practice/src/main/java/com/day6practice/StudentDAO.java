package com.day6practice;
import java.sql.*;
import java.util.*;
public class StudentDAO {
    private final Connection connection;
    public StudentDAO(Connection connection) { this.connection = connection; }

    public void add(Student s) throws SQLException {
        String sql = "INSERT INTO students(name,email,age,course,marks) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1,s.getName()); ps.setString(2,s.getEmail());
            ps.setInt(3,s.getAge()); ps.setString(4,s.getCourse());
            ps.setDouble(5,s.getMarks()); ps.executeUpdate();
        }
    }

    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM students");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Student(rs.getString("name"),rs.getString("email"),
                    rs.getInt("age"),rs.getString("course"),rs.getDouble("marks")));
        }
        return list;
    }
}
