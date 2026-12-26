package dto;

import java.io.Serializable;
import java.sql.Timestamp;
public class Place implements Serializable {

    private static final long serialVersionUID = 1L;

    private String city;
    private String placeName;
    private String category;
    private String address;
    private String description;
    private int rating;
    private String imageFileName;
    private String writerId;
    private int placeId;
    private Timestamp createdAt;
    public Place() {
    }

    public Place(
            String city,
            String placeName,
            String category,
            String address,
            String description,
            int rating,
            String imageFileName,
            String writerId) {

        this.city = city;
        this.placeName = placeName;
        this.category = category;
        this.address = address;
        this.description = description;
        this.rating = rating;
        this.imageFileName = imageFileName;
        this.writerId = writerId;
    }

    public String getCity() {
        return city;
    }

    public String getPlaceName() {
        return placeName;
    }

    public String getCategory() {
        return category;
    }

    public String getAddress() {
        return address;
    }

    public String getDescription() {
        return description;
    }

    public int getRating() {
        return rating;
    }

    public String getImageFileName() {
        return imageFileName;
    }

    public String getWriterId() {
        return writerId;
    }
    public int getPlaceId() {
        return placeId;
    }

    public void setPlaceId(int placeId) {
        this.placeId = placeId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}