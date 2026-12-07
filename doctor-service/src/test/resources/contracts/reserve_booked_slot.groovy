import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "reserving an already booked slot is rejected with a conflict"
    request {
        method PUT()
        url "/internal/slots/2/reserve"
    }
    response {
        status CONFLICT()
        headers {
            contentType applicationJson()
        }
        body(error: "Slot 2 is already booked")
    }
}
