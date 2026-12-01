CREATE TABLE shifts (

    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_id BIGINT NOT NULL,
    start_at DATETIME(6) NOT NULL,
    end_at DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,

    CONSTRAINT pk_shifts PRIMARY KEY (id)
);

CREATE TABLE swap_requests (

    id BIGINT NOT NULL AUTO_INCREMENT,
    shift_id BIGINT NOT NULL,
    requester_employee_id BIGINT NOT NULL,
    target_employee_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,

    CONSTRAINT pk_swap_requests PRIMARY KEY (id),

    CONSTRAINT fk_swap_requests_shift FOREIGN KEY (shift_id) REFERENCES shifts (id)
);