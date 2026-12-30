    package com.abegyi.Letter_Allocation.service;

    import com.abegyi.Letter_Allocation.entity.Person;
    import com.abegyi.Letter_Allocation.repository.LetterRepository;
    import com.abegyi.Letter_Allocation.repository.PersonRepository;
    import org.springframework.stereotype.Service;
    import com.abegyi.Letter_Allocation.repository.LetterRepository;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.List;

    @Service
    public class    PersonService {
        private final PersonRepository personRepository;
        private final LetterRepository letterRepository;

        public PersonService(PersonRepository personRepository, LetterRepository letterRepository){
            this.personRepository = personRepository;
            this.letterRepository = letterRepository;
        }

        ///// ========= METHOD TO FETCH EVERY PERSON ======= /////////////////
        public List<Person> getAllPeople(){
            return personRepository.findAll();
        }



        ///// ======== METHOD TO FIND A PERSON ======== ////////////////
        public Person getPersonById(Integer id){
            return personRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Person not found"));
        }



        ////// ======= SEARCH FOR PERSON(AI HELPED IN THIS ONE) ===== /////
        public List<Person> searchPeople(String keyword) {
            // nothing typed: show everyone
            if (keyword == null || keyword.isBlank()) {
                return getAllPeople();
            }

            String text = keyword.trim();

            // anything containing a digit: search the number fields
            if (text.matches(".*\\d.*")) {
                Integer approved = text.matches("\\d{1,9}") ? Integer.valueOf(text) : null;
                return personRepository
                        .findByApprovedNumberOrHouseNumberAllocatedIgnoreCaseOrOldAllocatedNumberIgnoreCase(
                                approved, text, text);
            }

            // otherwise: search names
            return personRepository
                    .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(text, text);
        }



        ///// ======= CREATE A NEW PERSON ======= /////////////
        public Person createPerson(Person person){
            // TO CHECK IF THE HOUSE ALLOCATED NUMBER ALREADY EXIST
            if(personRepository.existsByHouseNumberAllocated(person.getHouseNumberAllocated())){
                throw new IllegalArgumentException("House Number Already Exist");
            }
            // TO CHECK IF THE APPROVED NUMBER ALREADY EXIST
            if(personRepository.existsByApprovedNumber(person.getApprovedNumber())){
                throw new IllegalArgumentException("Approved Number already exist");
            }

            // METHOD TO CHECK IF THE AMOUNT PAID IS GREATER THAN FULL PAYMENT
            checkAmounts(person);

//            person.setVerification(Verification.Not_verified);

            return personRepository.save(person);
        }



        ////// ======== UPDATE THE PERSON ======= ////////////
        public Person updatePerson(Person person){
            // TO CHECK IF THE PERSON EXIST
            Person existing = personRepository.findById(person.getPersonId())
                    .orElseThrow(() -> new IllegalArgumentException("Person does not exist"));

            // TO CHECK IF THE HOUSE NUMBER ALLOCATION EXIST BUT BY DIFFERENT PERSON
            if(personRepository.existsByHouseNumberAllocatedAndPersonIdNot(person.getHouseNumberAllocated(), person.getPersonId())){
                throw new IllegalArgumentException("House Number Already Exist");
            }
            // TO CHECK IF THE APPROVED NUMBER ALREADY EXIST BUT BY DIFFERENT PERSON
            if(personRepository.existsByApprovedNumberAndPersonIdNot(person.getApprovedNumber(), person.getPersonId())){
                throw new IllegalArgumentException("Approved Number Already exist");
            }

            // METHOD TO CHECK IF THE AMOUNT PAID IS GREATER THAN THE FULL AMOUNT
           checkAmounts(person);

            // TO SET THE VALUES TO THE EXISTING PERSON
            existing.setFirstName(person.getFirstName());
            existing.setLastName(person.getLastName());
            existing.setEmail(person.getEmail());
            existing.setPhoneNumber(person.getPhoneNumber());
            existing.setHouseType(person.getHouseType());
            existing.setHouseNumberAllocated(person.getHouseNumberAllocated());
            existing.setApprovedNumber(person.getApprovedNumber());
            existing.setOldAllocatedNumber(person.getOldAllocatedNumber());
            existing.setFullAmount(person.getFullAmount());
            existing.setAmountPaid(person.getAmountPaid());
            existing.setContactAddress(person.getContactAddress());
            existing.setGender(person.getGender());
            existing.setState(person.getState());
            existing.setVerification(person.getVerification());
            existing.setLevelOfWork(person.getLevelOfWork());
            existing.setReferenceType(person.getReferenceType());

            return personRepository.save(existing);
        }

        ////// ======= DELETE A PERSON ======= //////////
        @Transactional
        public void deletePerson(Integer id){
            Person person = getPersonById(id);
            letterRepository.deleteByPersonPersonId(id);   // letters first
            personRepository.delete(person);
        }



        ////// ====== HELPER METHOD TO CHECK AMOUNT ====== /////////
        private void checkAmounts(Person person){
            // TO CHECK IF THE AMOUNTS ARE EMPTY
            if(person.getFullAmount() == null || person.getAmountPaid() == null){
                throw new IllegalArgumentException("Both amounts are required");
            }

            // TO CHECK IF THE AMOUNT PAID IS GREATER THAN THE FULL AMOUNT
            if(person.getAmountPaid().compareTo(person.getFullAmount()) > 0){
                throw new IllegalArgumentException("Amount paid is more than full amount");
            }
        }

    }
