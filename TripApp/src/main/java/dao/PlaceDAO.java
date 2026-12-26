package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dto.Place;
import util.DBConnection;

public class PlaceDAO {

    public int insertPlace(Place place) throws SQLException {
        String sql = "INSERT INTO place "
                + "(city, place_name, category, address, description, rating, "
                + "image_file_name, writer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, place.getCity());
            stmt.setString(2, place.getPlaceName());
            stmt.setString(3, place.getCategory());
            stmt.setString(4, place.getAddress());
            stmt.setString(5, place.getDescription());
            stmt.setInt(6, place.getRating());
            stmt.setString(7, place.getImageFileName());
            stmt.setString(8, place.getWriterId());

            return stmt.executeUpdate();
        }
    }

    public ArrayList<Place> getPlacesByWriter(String writerId) throws SQLException {
        String sql = "SELECT * FROM place WHERE writer_id = ? ORDER BY created_at DESC";
        return findPlaces(sql, writerId);
    }

    public ArrayList<Place> getPlacesByCity(String city) throws SQLException {
        String sql = "SELECT * FROM place WHERE city = ? "
                + "ORDER BY rating DESC, created_at DESC";
        return findPlaces(sql, city);
    }

    public Place getPlaceById(int placeId) throws SQLException {
        String sql = "SELECT * FROM place WHERE place_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, placeId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? readPlace(rs) : null;
            }
        }
    }

    public int updatePlace(Place place) throws SQLException {
        String sql = "UPDATE place SET city = ?, place_name = ?, category = ?, "
                + "address = ?, description = ?, rating = ?, "
                + "image_file_name = COALESCE(?, image_file_name) "
                + "WHERE place_id = ? AND writer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, place.getCity());
            stmt.setString(2, place.getPlaceName());
            stmt.setString(3, place.getCategory());
            stmt.setString(4, place.getAddress());
            stmt.setString(5, place.getDescription());
            stmt.setInt(6, place.getRating());
            stmt.setString(7, place.getImageFileName());
            stmt.setInt(8, place.getPlaceId());
            stmt.setString(9, place.getWriterId());

            return stmt.executeUpdate();
        }
    }

    public int deletePlace(int placeId, String writerId) throws SQLException {
        String sql = "DELETE FROM place WHERE place_id = ? AND writer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, placeId);
            stmt.setString(2, writerId);

            return stmt.executeUpdate();
        }
    }

    private ArrayList<Place> findPlaces(String sql, String value) throws SQLException {
        ArrayList<Place> places = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, value);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    places.add(readPlace(rs));
                }
            }
        }

        return places;
    }

    private Place readPlace(ResultSet rs) throws SQLException {
        Place place = new Place(
                rs.getString("city"),
                rs.getString("place_name"),
                rs.getString("category"),
                rs.getString("address"),
                rs.getString("description"),
                rs.getInt("rating"),
                rs.getString("image_file_name"),
                rs.getString("writer_id")
        );

        place.setPlaceId(rs.getInt("place_id"));
        place.setCreatedAt(rs.getTimestamp("created_at"));
        return place;
    }
}