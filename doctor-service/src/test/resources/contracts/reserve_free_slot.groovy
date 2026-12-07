import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "reserving a free slot returns the booked slot with its doctor"
    request {
        method PUT()
        url "/internal/slots/1/reserve"
    }
    response {
        status OK()
        headers {
            contentType applicationJson()
        }
        body(
                id: 1,
                doctorId: 10,
                doctorName: "Dr. Sami Ben Ali",
                startTime: "2030-01-01T09:00:00",
                endTime: "2030-01-01T09:30:00",
                status: "BOOKED"
        )
    }
}
