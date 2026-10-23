package models;

public interface Classifier {
    Category classify(RawPoint point, Dataframe dataframe);
}
