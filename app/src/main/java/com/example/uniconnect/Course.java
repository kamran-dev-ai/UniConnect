package com.example.uniconnect;

import java.io.Serializable;

public class Course implements Serializable {
    public long id;
    public String code;
    public String title;
    public String instructor;
    public int credits;
    public boolean favourite;

    public Course(long id, String code, String title, String instructor, int credits, boolean favourite) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.instructor = instructor;
        this.credits = credits;
        this.favourite = favourite;
    }

    public Course(String code, String title, String instructor, int credits, boolean favourite) {
        this(0, code, title, instructor, credits, favourite);
    }
}
