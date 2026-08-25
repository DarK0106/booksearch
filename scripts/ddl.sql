CREATE TABLE books (
    id              NUMBER             NOT NULL,
    title           VARCHAR2(200 CHAR) NOT NULL,
    author          VARCHAR2(100 CHAR) NOT NULL,
    publisher       VARCHAR2(100 CHAR) NOT NULL,
    category        VARCHAR2(50 CHAR)  NOT NULL,
    published_date  VARCHAR2(10 CHAR)  NOT NULL,
    isbn            VARCHAR2(13 CHAR)  NOT NULL,
    price           NUMBER(10)         NOT NULL,
    stock           NUMBER(10)         NOT NULL,
    CONSTRAINT pk_books PRIMARY KEY (id)
);

CREATE INDEX idx_books_title ON books (title);
