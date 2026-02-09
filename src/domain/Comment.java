package domain;

import java.time.LocalDateTime;

public class Comment {
        private int id;
        private String text;
        private User author;
        private LocalDateTime time;

        public Comment(String text, User author) {
            this.text = text;
            this.author = author;
            this.time = LocalDateTime.now();
        }

        public void setId(int id) {
        this.id = id;
    }

        public int getId() {
        return id;
    }

        public String getText() {
            return text;
        }

        public User getAuthor() {
            return author;
        }

        public LocalDateTime getTime() {
            return time;
        }


}
