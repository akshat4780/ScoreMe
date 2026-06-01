//T1	Fix: LoanAccountService.getOverdueLoans()
//Marks: 20  |  Fix all defects, add // FIX: comments
  //BUG    


public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {

    // FIX: Return empty list instead of failing when input is null
    if (accounts == null) {
        return Collections.emptyList();
    }

    // FIX: Initialize result list
    List<LoanAccount> result = new ArrayList<>();

    // FIX: Create current date once
    Date today = new Date();

    for (LoanAccount account : accounts) {

        // FIX: Skip null account entries
        if (account == null) {
            continue;
        }

        // FIX: Prevent NullPointerException when due date is missing
        if (account.getDueDate() == null) {
            continue;
        }

        if (account.getDueDate().before(today)) {

            // FIX: Prevent NullPointerException if balance is nullable
            if (account.getOutstandingBalance() != null
                    && account.getOutstandingBalance() > 0) {

                result.add(account);
            }
        }
    }

    return result;
}

