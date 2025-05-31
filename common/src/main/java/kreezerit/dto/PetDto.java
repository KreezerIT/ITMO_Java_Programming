package kreezerit.dto;

import kreezerit.util.PetColor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDto {
    private Long id;

    private String name;

    private LocalDate birthDate;

    private String breed;

    private PetColor color;

    private int tailLength;

    private List<PetShortDto> friends;

    private Long ownerId;
}
