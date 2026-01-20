package model;

import java.sql.Connection;
import java.time.LocalDateTime;

public class BookingService {

    public static Ticket bookTicket(int userId, int scheduleId, int quantity) throws Exception {
        try (Connection conn = JDBC.getConnection()) {
            conn.setAutoCommit(false);

            //  Lấy lịch
            TrainSchedule schedule = TrainScheduleDAO.getById(scheduleId, conn);
            if (schedule == null || schedule.getAvailableSeats() < quantity) {
                conn.rollback();
                return null;
            }

            //  Giảm ghế
            boolean updated = TrainScheduleDAO.decreaseAvailableSeats(scheduleId, quantity, conn);
            if (!updated) {
                conn.rollback();
                return null;
            }

            //  Tạo Ticket
            int totalPrice = Ticket.calculateTotal(quantity, schedule.getPrice());
            Ticket ticket = new Ticket(userId, scheduleId, quantity, totalPrice);

            //  Insert và lấy ID
            int ticketId = TicketDAO.insert(ticket, conn);
            if (ticketId <= 0) {
                conn.rollback();
                return null;
            }

            //  GÁN ID CHO TICKET
            ticket.setId(ticketId);

            conn.commit();
            return ticket;
        }
    }

}
