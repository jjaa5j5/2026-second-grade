package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import dto.Member;
import util.DBConnection;

public class MemberDAO {

    public boolean isMemberIdExists(String memberId)
            throws SQLException {

        String sql =
            "SELECT member_id "
            + "FROM TripAppDB.member "
            + "WHERE member_id = ?";

        try (
            Connection connection =
                DBConnection.getConnection();

            PreparedStatement pstmt =
                connection.prepareStatement(sql)
        ) {

            pstmt.setString(1, memberId);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertMember(Member member)
            throws SQLException {

        String sql =
            "INSERT INTO TripAppDB.member "
            + "(member_id, password, member_name) "
            + "VALUES (?, ?, ?)";

        try (
            Connection connection =
                DBConnection.getConnection();

            PreparedStatement pstmt =
                connection.prepareStatement(sql)
        ) {

            pstmt.setString(
                1,
                member.getMemberId()
            );

            pstmt.setString(
                2,
                member.getPassword()
            );

            pstmt.setString(
                3,
                member.getMemberName()
            );

            return pstmt.executeUpdate();
        }
    }

    public Member login(
            String memberId,
            String password)
            throws SQLException {

        String sql =
            "SELECT member_id, member_name "
            + "FROM TripAppDB.member "
            + "WHERE member_id = ? "
            + "AND password = ?";

        try (
            Connection connection =
                DBConnection.getConnection();

            PreparedStatement pstmt =
                connection.prepareStatement(sql)
        ) {

            pstmt.setString(1, memberId);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    return new Member(
                        rs.getString("member_id"),
                        null,
                        rs.getString("member_name")
                    );
                }

                return null;
            }
        }
    }
}