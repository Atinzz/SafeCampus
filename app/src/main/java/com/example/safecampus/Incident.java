package com.example.safecampus;

public class Incident {
    public final long id;
    public final String type;
    public final String description;
    public final String datetime;
    public final String reportedBy;
    public final double lat;
    public final double lng;
    public final String photoUri;

    public Incident(long id, String type, String description, String datetime,
                    String reportedBy, double lat, double lng, String photoUri) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.datetime = datetime;
        this.reportedBy = reportedBy;
        this.lat = lat;
        this.lng = lng;
        this.photoUri = photoUri;
    }
}
